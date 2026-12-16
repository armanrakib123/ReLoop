package com.reloop.identity.infrastructure;

import com.reloop.identity.domain.OrganizationMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationMembershipRepository extends JpaRepository<OrganizationMembership, UUID> {
    List<OrganizationMembership> findByUserIdAndActiveTrueOrderByCreatedAtAsc(UUID userId);
    List<OrganizationMembership> findByUserIdAndOrganizationIdAndActiveTrue(UUID userId, UUID organizationId);
    List<OrganizationMembership> findByOrganizationIdAndActiveTrue(UUID organizationId);
    boolean existsByUserIdAndOrganizationIdAndRoleCodeAndActiveTrue(UUID userId, UUID organizationId, String roleCode);
}
