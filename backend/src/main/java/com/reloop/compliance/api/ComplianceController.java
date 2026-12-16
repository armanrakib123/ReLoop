package com.reloop.compliance.api;

import com.reloop.compliance.application.ComplianceService;
import com.reloop.compliance.domain.DisputeCase;
import com.reloop.compliance.domain.EnvironmentalPermit;
import com.reloop.compliance.domain.SafetyIncident;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ComplianceController {

    private final ComplianceService complianceService;

    public ComplianceController(ComplianceService complianceService) {
        this.complianceService = complianceService;
    }

    @PostMapping("/compliance/permits")
    public EnvironmentalPermit createPermit(@RequestBody ComplianceService.CreatePermitDto dto) {
        return complianceService.registerPermit(dto);
    }

    @GetMapping("/compliance/permits")
    public List<EnvironmentalPermit> listPermits() {
        return complianceService.listPermits();
    }

    @PostMapping("/compliance/incidents")
    public SafetyIncident reportIncident(@RequestBody ComplianceService.ReportIncidentDto dto) {
        return complianceService.reportIncident(dto);
    }

    @GetMapping("/compliance/incidents")
    public List<SafetyIncident> listIncidents() {
        return complianceService.listIncidents();
    }

    @GetMapping("/disputes")
    public List<DisputeCase> listDisputes() {
        return complianceService.listDisputes();
    }

    @PostMapping("/disputes/{id}/resolve")
    public DisputeCase resolveDispute(@PathVariable UUID id, @RequestBody ComplianceService.ResolveDisputeDto dto) {
        return complianceService.resolveDispute(id, dto);
    }
}
