package com.reloop.organization.infrastructure;

import com.reloop.organization.domain.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BranchRepository extends JpaRepository<Branch, UUID> {
    List<Branch> findByOrganizationId(UUID organizationId);
}
