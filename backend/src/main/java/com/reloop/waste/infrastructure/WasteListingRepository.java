package com.reloop.waste.infrastructure;

import com.reloop.waste.domain.MaterialCategory;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.WasteListing;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WasteListingRepository extends JpaRepository<WasteListing, UUID> {
    List<WasteListing> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<WasteListing> findByLifecycleStateOrderByCreatedAtDesc(MaterialLifecycleState state);
    List<WasteListing> findByLifecycleStateAndMaterialCategory(MaterialLifecycleState state, MaterialCategory category);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WasteListing w WHERE w.id = :id")
    Optional<WasteListing> findByIdForUpdate(@Param("id") UUID id);
}
