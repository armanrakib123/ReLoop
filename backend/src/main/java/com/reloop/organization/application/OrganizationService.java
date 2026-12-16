package com.reloop.organization.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.common.TenantAccessDeniedException;
import com.reloop.identity.domain.OrganizationMembership;
import com.reloop.identity.domain.RoleDefinition;
import com.reloop.identity.domain.UserAccount;
import com.reloop.identity.infrastructure.OrganizationMembershipRepository;
import com.reloop.identity.infrastructure.UserAccountRepository;
import com.reloop.organization.domain.Branch;
import com.reloop.organization.domain.Organization;
import com.reloop.organization.domain.OrganizationCategory;
import com.reloop.organization.infrastructure.BranchRepository;
import com.reloop.organization.infrastructure.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepo;
    private final BranchRepository branchRepo;
    private final OrganizationMembershipRepository membershipRepo;
    private final UserAccountRepository userRepo;
    private final AuditService auditService;

    public OrganizationService(OrganizationRepository organizationRepo,
                               BranchRepository branchRepo,
                               OrganizationMembershipRepository membershipRepo,
                               UserAccountRepository userRepo,
                               AuditService auditService) {
        this.organizationRepo = organizationRepo;
        this.branchRepo = branchRepo;
        this.membershipRepo = membershipRepo;
        this.userRepo = userRepo;
        this.auditService = auditService;
    }

    public record CreateOrganizationRequest(String code, String name, OrganizationCategory category,
                                            String registrationNumber, String countryCode, String city,
                                            Double latitude, Double longitude) {}
    public record AddMemberRequest(String email, String roleCode, String department) {}
    public record CreateBranchRequest(String name, String branchType, String city, String address,
                                      Double latitude, Double longitude) {}
    public record MemberView(UUID membershipId, UUID userId, String email, String fullName, String roleCode, String department) {}

    @Transactional
    public Organization createOrganization(CreateOrganizationRequest req) {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (organizationRepo.existsByCode(req.code())) {
            throw new BusinessException("Organization code already exists: " + req.code(), HttpStatus.CONFLICT);
        }
        Organization org = organizationRepo.save(new Organization(
                req.code(), req.name(), req.category(), req.registrationNumber(),
                req.countryCode(), req.city(), req.latitude(), req.longitude()
        ));
        // Grant creator ORGANIZATION_OWNER role in this new organization
        membershipRepo.save(new OrganizationMembership(user.userId(), org.getId(), RoleDefinition.ORGANIZATION_OWNER.name(), "Executive"));
        auditService.record(org.getId(), user.userId(), "ORG_CREATED", "Organization", org.getId().toString(), org.getName());
        return org;
    }

    @Transactional(readOnly = true)
    public List<Organization> listOrganizations() {
        return organizationRepo.findAll();
    }

    @Transactional(readOnly = true)
    public Organization getOrganization(UUID id) {
        return organizationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + id));
    }

    @Transactional
    public Organization verifyOrganization(UUID id, String status) {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (!user.hasAnyRole(RoleDefinition.PLATFORM_SUPER_ADMIN.name(), RoleDefinition.REGIONAL_ADMIN.name(),
                RoleDefinition.GOVERNMENT_REGULATOR.name(), RoleDefinition.COMPLIANCE_OFFICER.name())) {
            throw new TenantAccessDeniedException("Only platform admins or regulators can verify organizations");
        }
        Organization org = getOrganization(id);
        org.setVerificationStatus(status);
        auditService.record(org.getId(), user.userId(), "ORG_VERIFIED", "Organization", org.getId().toString(), "Status=" + status);
        return organizationRepo.save(org);
    }

    @Transactional
    public MemberView addMember(UUID orgId, AddMemberRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        SecurityContextUtil.assertOrganizationAccess(orgId);
        // Validate role exists
        RoleDefinition.valueOf(req.roleCode());
        UserAccount targetUser = userRepo.findByEmailIgnoreCase(req.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found by email: " + req.email()));
        if (membershipRepo.existsByUserIdAndOrganizationIdAndRoleCodeAndActiveTrue(targetUser.getId(), orgId, req.roleCode())) {
            throw new BusinessException("User already holds role " + req.roleCode() + " in this organization", HttpStatus.CONFLICT);
        }
        OrganizationMembership saved = membershipRepo.save(
                new OrganizationMembership(targetUser.getId(), orgId, req.roleCode(), req.department()));
        auditService.record(orgId, actor.userId(), "MEMBER_ADDED", "OrganizationMembership", saved.getId().toString(),
                targetUser.getEmail() + " -> " + req.roleCode());
        return new MemberView(saved.getId(), targetUser.getId(), targetUser.getEmail(), targetUser.getFullName(),
                saved.getRoleCode(), saved.getDepartment());
    }

    @Transactional(readOnly = true)
    public List<MemberView> listMembers(UUID orgId) {
        SecurityContextUtil.assertOrganizationAccess(orgId);
        return membershipRepo.findByOrganizationIdAndActiveTrue(orgId).stream()
                .map(m -> {
                    UserAccount u = userRepo.findById(m.getUserId()).orElse(null);
                    return new MemberView(m.getId(), m.getUserId(),
                            u != null ? u.getEmail() : "unknown",
                            u != null ? u.getFullName() : "Unknown",
                            m.getRoleCode(), m.getDepartment());
                })
                .toList();
    }

    @Transactional
    public Branch createBranch(UUID orgId, CreateBranchRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        SecurityContextUtil.assertOrganizationAccess(orgId);
        Branch branch = branchRepo.save(new Branch(orgId, req.name(), req.branchType(), req.city(), req.address(), req.latitude(), req.longitude()));
        auditService.record(orgId, actor.userId(), "BRANCH_CREATED", "Branch", branch.getId().toString(), branch.getName());
        return branch;
    }

    @Transactional(readOnly = true)
    public List<Branch> listBranches(UUID orgId) {
        SecurityContextUtil.assertOrganizationAccess(orgId);
        return branchRepo.findByOrganizationId(orgId);
    }
}
