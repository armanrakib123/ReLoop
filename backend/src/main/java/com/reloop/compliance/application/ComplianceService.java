package com.reloop.compliance.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.compliance.domain.DisputeCase;
import com.reloop.compliance.domain.EnvironmentalPermit;
import com.reloop.compliance.domain.SafetyIncident;
import com.reloop.compliance.infrastructure.DisputeCaseRepository;
import com.reloop.compliance.infrastructure.EnvironmentalPermitRepository;
import com.reloop.compliance.infrastructure.SafetyIncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ComplianceService {

    private final EnvironmentalPermitRepository permitRepo;
    private final SafetyIncidentRepository incidentRepo;
    private final DisputeCaseRepository disputeRepo;
    private final AuditService auditService;

    public ComplianceService(EnvironmentalPermitRepository permitRepo,
                             SafetyIncidentRepository incidentRepo,
                             DisputeCaseRepository disputeRepo,
                             AuditService auditService) {
        this.permitRepo = permitRepo;
        this.incidentRepo = incidentRepo;
        this.disputeRepo = disputeRepo;
        this.auditService = auditService;
    }

    public record CreatePermitDto(String permitNumber, String permitType, String jurisdiction, LocalDate validUntil) {}
    public record ReportIncidentDto(String title, String severity, String description) {}
    public record ResolveDisputeDto(String resolutionNotes) {}

    @Transactional
    public EnvironmentalPermit registerPermit(CreatePermitDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        EnvironmentalPermit permit = permitRepo.save(
                new EnvironmentalPermit(orgId, dto.permitNumber(), dto.permitType(), dto.jurisdiction(), dto.validUntil()));
        auditService.record(orgId, actor.userId(), "PERMIT_REGISTERED", "EnvironmentalPermit",
                permit.getId().toString(), dto.permitNumber());
        return permit;
    }

    @Transactional(readOnly = true)
    public List<EnvironmentalPermit> listPermits() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (user.platformAdmin()) return permitRepo.findAll();
        return permitRepo.findByOrganizationId(SecurityContextUtil.requireActiveOrganizationId());
    }

    @Transactional
    public SafetyIncident reportIncident(ReportIncidentDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        SafetyIncident incident = incidentRepo.save(
                new SafetyIncident(orgId, dto.title(), dto.severity(), dto.description(), actor.userId()));
        auditService.record(orgId, actor.userId(), "SAFETY_INCIDENT_REPORTED", "SafetyIncident",
                incident.getId().toString(), dto.severity() + ": " + dto.title());
        return incident;
    }

    @Transactional(readOnly = true)
    public List<SafetyIncident> listIncidents() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (user.platformAdmin()) return incidentRepo.findAll();
        return incidentRepo.findByOrganizationIdOrderByReportedAtDesc(SecurityContextUtil.requireActiveOrganizationId());
    }

    @Transactional
    public DisputeCase openSystemDispute(UUID orgId, UUID shipmentId, UUID contractId, String type, String summary) {
        return disputeRepo.save(new DisputeCase(orgId, shipmentId, contractId, type, summary));
    }

    @Transactional(readOnly = true)
    public List<DisputeCase> listDisputes() {
        return disputeRepo.findByOrderByCreatedAtDesc();
    }

    @Transactional
    public DisputeCase resolveDispute(UUID disputeId, ResolveDisputeDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        DisputeCase dc = disputeRepo.findById(disputeId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found: " + disputeId));
        dc.setStatus("RESOLVED");
        dc.setResolutionNotes(dto.resolutionNotes());
        dc.setResolvedAt(Instant.now());
        auditService.record(dc.getOrganizationId(), actor.userId(), "DISPUTE_RESOLVED", "DisputeCase",
                dc.getId().toString(), dto.resolutionNotes());
        return disputeRepo.save(dc);
    }
}
