package com.reloop.identity.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.common.TenantAccessDeniedException;
import com.reloop.identity.domain.OrganizationMembership;
import com.reloop.identity.domain.RoleDefinition;
import com.reloop.identity.domain.UserAccount;
import com.reloop.identity.infrastructure.JwtService;
import com.reloop.identity.infrastructure.OrganizationMembershipRepository;
import com.reloop.identity.infrastructure.UserAccountRepository;
import com.reloop.organization.domain.Organization;
import com.reloop.organization.infrastructure.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserAccountRepository userRepo;
    private final OrganizationMembershipRepository membershipRepo;
    private final OrganizationRepository organizationRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(UserAccountRepository userRepo,
                       OrganizationMembershipRepository membershipRepo,
                       OrganizationRepository organizationRepo,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuditService auditService) {
        this.userRepo = userRepo;
        this.membershipRepo = membershipRepo;
        this.organizationRepo = organizationRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    public record RegisterRequest(String email, String phone, String fullName, String password) {}
    public record LoginRequest(String email, String password, UUID organizationId) {}
    public record MembershipSummary(UUID organizationId, String organizationCode, String organizationName,
                                    String ecosystem, List<String> roles) {}
    public record AuthResponse(String accessToken, UUID userId, String email, String fullName,
                               UUID activeOrganizationId, Set<String> activeRoles, boolean platformAdmin,
                               List<MembershipSummary> memberships) {}

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new BusinessException("Email already registered: " + req.email(), HttpStatus.CONFLICT);
        }
        UserAccount user = userRepo.save(new UserAccount(
                req.email(), req.phone(), req.fullName(), passwordEncoder.encode(req.password())));
        auditService.record(null, user.getId(), "USER_REGISTERED", "UserAccount", user.getId().toString(), user.getEmail());
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getFullName(), null, Set.of(), false);
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), null, Set.of(), false, List.of());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        UserAccount user = userRepo.findByEmailIgnoreCase(req.email())
                .orElseThrow(() -> new BusinessException("Invalid email or password", HttpStatus.UNAUTHORIZED));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }
        return buildAuthResponse(user, req.organizationId());
    }

    @Transactional(readOnly = true)
    public AuthResponse switchOrganization(UUID targetOrgId) {
        CurrentUser current = SecurityContextUtil.requireCurrentUser();
        UserAccount user = userRepo.findById(current.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<OrganizationMembership> targetMemberships = membershipRepo
                .findByUserIdAndOrganizationIdAndActiveTrue(user.getId(), targetOrgId);
        boolean isAdmin = isPlatformAdmin(user.getId());
        if (targetMemberships.isEmpty() && !isAdmin) {
            throw new TenantAccessDeniedException("User is not a member of organization " + targetOrgId);
        }
        return buildAuthResponse(user, targetOrgId);
    }

    @Transactional(readOnly = true)
    public AuthResponse getMe() {
        CurrentUser current = SecurityContextUtil.requireCurrentUser();
        UserAccount user = userRepo.findById(current.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildAuthResponse(user, current.activeOrganizationId());
    }

    private AuthResponse buildAuthResponse(UserAccount user, UUID preferredOrgId) {
        List<OrganizationMembership> all = membershipRepo.findByUserIdAndActiveTrueOrderByCreatedAtAsc(user.getId());
        boolean platformAdmin = all.stream()
                .anyMatch(m -> m.getRoleCode().equals(RoleDefinition.PLATFORM_SUPER_ADMIN.name()));

        Map<UUID, List<OrganizationMembership>> byOrg = all.stream()
                .collect(Collectors.groupingBy(OrganizationMembership::getOrganizationId, LinkedHashMap::new, Collectors.toList()));

        UUID activeOrgId = preferredOrgId;
        if (activeOrgId == null && !byOrg.isEmpty()) {
            activeOrgId = byOrg.keySet().iterator().next();
        } else if (activeOrgId != null && !byOrg.containsKey(activeOrgId) && !platformAdmin) {
            throw new TenantAccessDeniedException("No active membership in organization " + activeOrgId);
        }

        Set<String> activeRoles = activeOrgId != null && byOrg.containsKey(activeOrgId)
                ? byOrg.get(activeOrgId).stream().map(OrganizationMembership::getRoleCode).collect(Collectors.toCollection(LinkedHashSet::new))
                : (platformAdmin ? Set.of(RoleDefinition.PLATFORM_SUPER_ADMIN.name()) : Set.of());

        List<MembershipSummary> summaries = new ArrayList<>();
        for (var entry : byOrg.entrySet()) {
            Organization org = organizationRepo.findById(entry.getKey()).orElse(null);
            if (org != null) {
                summaries.add(new MembershipSummary(
                        org.getId(), org.getCode(), org.getName(), org.getCategory().name(),
                        entry.getValue().stream().map(OrganizationMembership::getRoleCode).toList()
                ));
            }
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getFullName(), activeOrgId, activeRoles, platformAdmin);
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), activeOrgId, activeRoles, platformAdmin, summaries);
    }

    private boolean isPlatformAdmin(UUID userId) {
        return membershipRepo.findByUserIdAndActiveTrueOrderByCreatedAtAsc(userId).stream()
                .anyMatch(m -> m.getRoleCode().equals(RoleDefinition.PLATFORM_SUPER_ADMIN.name()));
    }
}
