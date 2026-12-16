package com.reloop.compliance.infrastructure;

import com.reloop.compliance.domain.SafetyIncident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SafetyIncidentRepository extends JpaRepository<SafetyIncident, UUID> {
    List<SafetyIncident> findByOrganizationIdOrderByReportedAtDesc(UUID organizationId);
}
