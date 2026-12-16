package com.reloop.organization.api;

import com.reloop.organization.application.OrganizationService;
import com.reloop.organization.domain.Branch;
import com.reloop.organization.domain.Organization;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    public record VerifyDto(String status) {}

    @PostMapping
    public Organization create(@Valid @RequestBody OrganizationService.CreateOrganizationRequest req) {
        return organizationService.createOrganization(req);
    }

    @GetMapping
    public List<Organization> list() {
        return organizationService.listOrganizations();
    }

    @GetMapping("/{id}")
    public Organization get(@PathVariable UUID id) {
        return organizationService.getOrganization(id);
    }

    @PostMapping("/{id}/verify")
    public Organization verify(@PathVariable UUID id, @RequestBody VerifyDto dto) {
        return organizationService.verifyOrganization(id, dto.status() != null ? dto.status() : "VERIFIED");
    }

    @PostMapping("/{id}/members")
    public OrganizationService.MemberView addMember(@PathVariable UUID id, @RequestBody OrganizationService.AddMemberRequest req) {
        return organizationService.addMember(id, req);
    }

    @GetMapping("/{id}/members")
    public List<OrganizationService.MemberView> listMembers(@PathVariable UUID id) {
        return organizationService.listMembers(id);
    }

    @PostMapping("/{id}/branches")
    public Branch createBranch(@PathVariable UUID id, @RequestBody OrganizationService.CreateBranchRequest req) {
        return organizationService.createBranch(id, req);
    }

    @GetMapping("/{id}/branches")
    public List<Branch> listBranches(@PathVariable UUID id) {
        return organizationService.listBranches(id);
    }
}
