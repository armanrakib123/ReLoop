package com.reloop.quality.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.common.TenantAccessDeniedException;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import com.reloop.quality.domain.InspectionRequest;
import com.reloop.quality.infrastructure.InspectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class QualityService {

    private final InspectionRepository inspectionRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final AuditService auditService;

    public QualityService(InspectionRepository inspectionRepo,
                          WasteListingRepository listingRepo,
                          MaterialBatchEventRepository eventRepo,
                          AuditService auditService) {
        this.inspectionRepo = inspectionRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.auditService = auditService;
    }

    public record CreateInspectionDto(UUID listingId, boolean independentReviewRequired, String notes) {}
    public record SubmitResultsDto(BigDecimal contaminationPct, BigDecimal moisturePct, String assignedGrade, String labReportRef, String notes) {}
    public record ApproveDto(boolean approved, String notes) {}

    @Transactional
    public InspectionRequest requestInspection(CreateInspectionDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        WasteListing listing = listingRepo.findById(dto.listingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + dto.listingId()));
        InspectionRequest req = inspectionRepo.save(new InspectionRequest(
                listing.getOrganizationId(), listing.getId(), dto.independentReviewRequired(), dto.notes()));
        auditService.record(listing.getOrganizationId(), actor.userId(), "INSPECTION_REQUESTED",
                "InspectionRequest", req.getId().toString(), "Listing=" + listing.getListingCode());
        return req;
    }

    @Transactional
    public InspectionRequest submitResults(UUID inspectionId, SubmitResultsDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        InspectionRequest req = inspectionRepo.findById(inspectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found: " + inspectionId));
        req.setInspectorId(actor.userId());
        req.setContaminationPct(dto.contaminationPct());
        req.setMoisturePct(dto.moisturePct());
        req.setAssignedGrade(dto.assignedGrade());
        req.setLabReportRef(dto.labReportRef());
        req.setNotes(dto.notes());
        req.setStatus("RESULTS_SUBMITTED");
        auditService.record(req.getOrganizationId(), actor.userId(), "LAB_RESULTS_SUBMITTED",
                "InspectionRequest", req.getId().toString(), "Grade=" + dto.assignedGrade());
        return inspectionRepo.save(req);
    }

    @Transactional
    public InspectionRequest decideInspection(UUID inspectionId, ApproveDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        InspectionRequest req = inspectionRepo.findById(inspectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found: " + inspectionId));
        if (!"RESULTS_SUBMITTED".equals(req.getStatus())) {
            throw new BusinessException("Lab results must be submitted before inspection decision");
        }
        if (req.isIndependentReviewRequired() && actor.userId().equals(req.getInspectorId())) {
            throw new TenantAccessDeniedException(
                    "Segregation of duties violation: inspector cannot self-approve an inspection requiring independent review");
        }
        req.setApproverId(actor.userId());
        req.setStatus(dto.approved() ? "APPROVED" : "REJECTED");
        req.setNotes(dto.notes());
        inspectionRepo.save(req);

        WasteListing listing = listingRepo.findById(req.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + req.getListingId()));
        if (dto.approved()) {
            listing.setQualityApproved(true);
            if (req.getAssignedGrade() != null) {
                listing.setMaterialGrade(req.getAssignedGrade());
            }
            if (listing.getLifecycleState() == MaterialLifecycleState.VERIFICATION_PENDING) {
                MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.VERIFIED);
                String prev = listing.getLifecycleState().name();
                listing.setLifecycleState(MaterialLifecycleState.VERIFIED);
                eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                        "QUALITY_VERIFIED", prev, MaterialLifecycleState.VERIFIED.name(),
                        actor.userId(), "Inspection approved: " + req.getLabReportRef()));
            }
        } else if (listing.getLifecycleState() == MaterialLifecycleState.VERIFICATION_PENDING) {
            MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.REJECTED);
            String prev = listing.getLifecycleState().name();
            listing.setLifecycleState(MaterialLifecycleState.REJECTED);
            eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                    "QUALITY_REJECTED", prev, MaterialLifecycleState.REJECTED.name(),
                    actor.userId(), dto.notes()));
        }
        listingRepo.save(listing);
        auditService.record(req.getOrganizationId(), actor.userId(),
                dto.approved() ? "INSPECTION_APPROVED" : "INSPECTION_REJECTED",
                "InspectionRequest", req.getId().toString(), dto.notes());
        return req;
    }

    @Transactional(readOnly = true)
    public List<InspectionRequest> listAll() {
        return inspectionRepo.findAll();
    }
}
