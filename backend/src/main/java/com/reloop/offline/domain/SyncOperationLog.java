package com.reloop.offline.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sync_operations")
public class SyncOperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String operationId;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 60)
    private String operationType;

    @Column(nullable = false, length = 30)
    private String syncStatus; // APPLIED, DUPLICATE_IGNORED, CONFLICT_NEEDS_REVIEW

    @Column(columnDefinition = "TEXT")
    private String payloadSummary;

    @Column(nullable = false)
    private Instant syncedAt = Instant.now();

    protected SyncOperationLog() {}

    public SyncOperationLog(String operationId, UUID organizationId, UUID userId, String operationType,
                            String syncStatus, String payloadSummary) {
        this.operationId = operationId;
        this.organizationId = organizationId;
        this.userId = userId;
        this.operationType = operationType;
        this.syncStatus = syncStatus;
        this.payloadSummary = payloadSummary;
    }

    public UUID getId() { return id; }
    public String getOperationId() { return operationId; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getUserId() { return userId; }
    public String getOperationType() { return operationType; }
    public String getSyncStatus() { return syncStatus; }
    public String getPayloadSummary() { return payloadSummary; }
    public Instant getSyncedAt() { return syncedAt; }
}
