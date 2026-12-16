package com.reloop.waste.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.waste.domain.*;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import com.reloop.workflow.application.WorkflowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class WasteService {

    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final WorkflowService workflowService;
    private final AuditService auditService;

    public WasteService(WasteListingRepository listingRepo,
                        MaterialBatchEventRepository eventRepo,
                        WorkflowService workflowService,
                        AuditService auditService) {
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.workflowService = workflowService;
        this.auditService = auditService;
    }

    public record CreateListingRequest(String title, String description, MaterialCategory materialCategory,
                                       String materialGrade, HazardLevel hazardLevel, BigDecimal totalQuantityKg,
                                       BigDecimal expectedPricePerKg, String currency, String city,
                                       Double latitude, Double longitude, boolean recurring) {}

    public record ClassifyRequest(MaterialCategory materialCategory, String materialGrade,
                                  HazardLevel hazardLevel, String reason) {}

    @Transactional
    public WasteListing createListing(CreateListingRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        String code = "WL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        WasteListing listing = new WasteListing(
                orgId, code, req.title(), req.description(),
                req.materialCategory(), req.materialGrade(), req.hazardLevel(),
                req.totalQuantityKg(), req.expectedPricePerKg(), req.currency(),
                req.city(), req.latitude(), req.longitude(), req.recurring(), actor.userId()
        );
        listing.setAiSuggestedRoute(suggestRecyclingRoute(req.materialCategory()));
        WasteListing saved = listingRepo.save(listing);

        recordEvent(saved, "LISTING_CREATED", null, MaterialLifecycleState.CREATED, actor.userId(), "Initial waste batch registered");
        auditService.record(orgId, actor.userId(), "WASTE_LISTING_CREATED", "WasteListing", saved.getId().toString(), saved.getListingCode());
        return saved;
    }

    @Transactional
    public WasteListing classifyListing(UUID listingId, ClassifyRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        WasteListing listing = getListingChecked(listingId);
        SecurityContextUtil.assertOrganizationAccess(listing.getOrganizationId());

        MaterialLifecycleState prev = listing.getLifecycleState();
        MaterialStateMachine.validateTransition(prev, MaterialLifecycleState.CLASSIFIED);

        listing.setMaterialCategory(req.materialCategory());
        if (req.materialGrade() != null) listing.setMaterialGrade(req.materialGrade());
        if (req.hazardLevel() != null) listing.setHazardLevel(req.hazardLevel());
        listing.setAiSuggestedRoute(suggestRecyclingRoute(req.materialCategory()));
        listing.setLifecycleState(MaterialLifecycleState.CLASSIFIED);

        WasteListing saved = listingRepo.save(listing);
        recordEvent(saved, "MATERIAL_CLASSIFIED", prev, MaterialLifecycleState.CLASSIFIED, actor.userId(),
                req.reason() != null ? req.reason() : "Human-verified classification");
        return saved;
    }

    @Transactional
    public WorkflowService.WorkflowDetail submitForVerification(UUID listingId) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        WasteListing listing = getListingChecked(listingId);
        SecurityContextUtil.assertOrganizationAccess(listing.getOrganizationId());

        MaterialLifecycleState prev = listing.getLifecycleState();
        MaterialStateMachine.validateTransition(prev, MaterialLifecycleState.VERIFICATION_PENDING);

        listing.setLifecycleState(MaterialLifecycleState.VERIFICATION_PENDING);
        listingRepo.save(listing);

        recordEvent(listing, "VERIFICATION_REQUESTED", prev, MaterialLifecycleState.VERIFICATION_PENDING,
                actor.userId(), "Submitted to conditional approval workflow & quality verification");
        return workflowService.initiateListingApproval(listing);
    }

    @Transactional
    public WasteListing publishListing(UUID listingId) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        WasteListing listing = getListingChecked(listingId);
        SecurityContextUtil.assertOrganizationAccess(listing.getOrganizationId());

        if ((listing.getHazardLevel() == HazardLevel.HIGH || listing.getHazardLevel() == HazardLevel.HAZARDOUS_RESTRICTED)
                && (!listing.isQualityApproved() || !listing.isWorkflowApproved())) {
            throw new BusinessException("Restricted or hazardous material cannot be published without both quality and multi-level workflow approval");
        }
        if (listing.getLifecycleState() == MaterialLifecycleState.CLASSIFIED && listing.getHazardLevel() == HazardLevel.LOW) {
            // Low-risk material fast path: CLASSIFIED -> VERIFIED -> PUBLISHED
            MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.VERIFIED);
            listing.setLifecycleState(MaterialLifecycleState.VERIFIED);
        }

        MaterialLifecycleState prev = listing.getLifecycleState();
        MaterialStateMachine.validateTransition(prev, MaterialLifecycleState.PUBLISHED);
        listing.setLifecycleState(MaterialLifecycleState.PUBLISHED);

        WasteListing saved = listingRepo.save(listing);
        recordEvent(saved, "LISTING_PUBLISHED", prev, MaterialLifecycleState.PUBLISHED, actor.userId(), "Published to ReLoop Industrial Marketplace");
        auditService.record(saved.getOrganizationId(), actor.userId(), "WASTE_LISTING_PUBLISHED", "WasteListing", saved.getId().toString(), saved.getListingCode());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<WasteListing> listMyOrganizationListings() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (user.platformAdmin()) {
            return listingRepo.findAll();
        }
        return listingRepo.findByOrganizationIdOrderByCreatedAtDesc(SecurityContextUtil.requireActiveOrganizationId());
    }

    @Transactional(readOnly = true)
    public WasteListing getListingChecked(UUID id) {
        return listingRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Waste listing not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchEvent> getHistory(UUID listingId) {
        return eventRepo.findByBatchIdOrderByEventTimeAsc(listingId);
    }

    private void recordEvent(WasteListing listing, String eventType, MaterialLifecycleState prev,
                             MaterialLifecycleState next, UUID actorId, String reason) {
        eventRepo.save(new MaterialBatchEvent(
                listing.getOrganizationId(),
                listing.getId(),
                eventType,
                prev != null ? prev.name() : null,
                next.name(),
                actorId,
                reason
        ));
    }

    private String suggestRecyclingRoute(MaterialCategory category) {
        return switch (category) {
            case TEXTILE_SCRAP -> "Mechanical Shredding -> Recycled Cotton/Poly Fiber Spinning";
            case PLASTIC_HDPE, PLASTIC_PET, PLASTIC_PP -> "Sorting -> Hot Wash -> Extrusion Pelletizing";
            case METAL_ALUMINUM, METAL_STEEL -> "Magnetic Separation -> Smelting & Billet Casting";
            case PAPER_CARDBOARD -> "Pulping -> De-inking -> Kraft Board Pressing";
            case CHEMICAL_SOLVENT -> "Vacuum Distillation -> Hazardous Compliance Recovery";
            case E_WASTE -> "Authorized Dismantling -> Precious Metal Recovery";
            case ORGANIC_BIOMASS -> "Anaerobic Digestion -> Biogas & Bio-Compost";
            case GLASS_CULLET -> "Optical Sorting -> Furnace Remelting";
        };
    }
}
