package com.reloop.digitalpassport.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.digitalpassport.domain.MaterialPassport;
import com.reloop.digitalpassport.infrastructure.MaterialPassportRepository;
import com.reloop.recycling.domain.BatchGenealogyEdge;
import com.reloop.recycling.infrastructure.BatchGenealogyRepository;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class DigitalPassportService {

    private final MaterialPassportRepository passportRepo;
    private final BatchGenealogyRepository genealogyRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final AuditService auditService;

    public DigitalPassportService(MaterialPassportRepository passportRepo,
                                  BatchGenealogyRepository genealogyRepo,
                                  WasteListingRepository listingRepo,
                                  MaterialBatchEventRepository eventRepo,
                                  AuditService auditService) {
        this.passportRepo = passportRepo;
        this.genealogyRepo = genealogyRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.auditService = auditService;
    }

    public record IssuePassportDto(UUID batchId, UUID listingId, String materialName, String provenanceSummary, BigDecimal carbonAvoidedKg) {}
    public record PassportVerificationView(MaterialPassport passport, String verificationStatus, List<BatchGenealogyEdge> lineage) {}

    @Transactional
    public MaterialPassport issuePassport(IssuePassportDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        String code = "DPP-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        MaterialPassport passport = passportRepo.save(new MaterialPassport(
                code, dto.batchId(), dto.listingId(), orgId,
                dto.materialName(), dto.provenanceSummary(), dto.carbonAvoidedKg()
        ));

        if (dto.listingId() != null) {
            listingRepo.findById(dto.listingId()).ifPresent(listing -> {
                if (listing.getLifecycleState() == MaterialLifecycleState.PROCESSED) {
                    MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.CERTIFIED);
                    listing.setLifecycleState(MaterialLifecycleState.CERTIFIED);
                    listingRepo.save(listing);
                    eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                            "DIGITAL_PASSPORT_CERTIFIED", MaterialLifecycleState.PROCESSED.name(),
                            MaterialLifecycleState.CERTIFIED.name(), actor.userId(), "Passport issued: " + code));
                }
            });
        }
        auditService.record(orgId, actor.userId(), "PASSPORT_ISSUED", "MaterialPassport", passport.getId().toString(), code);
        return passport;
    }

    @Transactional(readOnly = true)
    public PassportVerificationView verifyPublic(String passportCode) {
        MaterialPassport passport = passportRepo.findByPassportCode(passportCode)
                .orElseThrow(() -> new ResourceNotFoundException("Digital Material Passport not found: " + passportCode));
        List<BatchGenealogyEdge> lineage = genealogyRepo.findByChildBatchId(passport.getBatchId());
        String status = passport.isRevoked() ? "REVOKED" : "VALID_AUTHENTIC";
        return new PassportVerificationView(passport, status, lineage);
    }

    @Transactional
    public MaterialPassport revokePassport(String passportCode, String reason) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        MaterialPassport passport = passportRepo.findByPassportCode(passportCode)
                .orElseThrow(() -> new ResourceNotFoundException("Digital Material Passport not found: " + passportCode));
        passport.setRevoked(true);
        passport.setRevocationReason(reason);
        auditService.record(passport.getIssuerOrgId(), actor.userId(), "PASSPORT_REVOKED",
                "MaterialPassport", passport.getId().toString(), reason);
        return passportRepo.save(passport);
    }

    @Transactional(readOnly = true)
    public List<MaterialPassport> listAll() {
        return passportRepo.findAll();
    }
}
