package com.reloop.compliance.infrastructure;

import com.reloop.compliance.domain.EnvironmentalPermit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnvironmentalPermitRepository extends JpaRepository<EnvironmentalPermit, UUID> {
    List<EnvironmentalPermit> findByOrganizationId(UUID organizationId);
}
