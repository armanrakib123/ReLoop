package com.reloop.quality.infrastructure;

import com.reloop.quality.domain.InspectionRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InspectionRepository extends JpaRepository<InspectionRequest, UUID> {
    List<InspectionRequest> findByListingIdOrderByCreatedAtDesc(UUID listingId);
    List<InspectionRequest> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}
