package com.reloop.offline.infrastructure;

import com.reloop.offline.domain.SyncOperationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SyncOperationLogRepository extends JpaRepository<SyncOperationLog, UUID> {
    Optional<SyncOperationLog> findByOperationId(String operationId);
    List<SyncOperationLog> findTop50ByOrganizationIdOrderBySyncedAtDesc(UUID organizationId);
}
