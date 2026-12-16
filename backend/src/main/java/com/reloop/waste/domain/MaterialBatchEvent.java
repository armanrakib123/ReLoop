package com.reloop.waste.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "material_batch_events")
public class MaterialBatchEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private UUID batchId;

    @Column(nullable = false, length = 100)
    private String eventType;

    @Column(length = 50)
    private String previousState;

    @Column(length = 50)
    private String newState;

    @Column(nullable = false)
    private UUID actorId;

    @Column(nullable = false)
    private Instant eventTime = Instant.now();

    @Column(columnDefinition = "TEXT")
    private String reason;

    protected MaterialBatchEvent() {}

    public MaterialBatchEvent(UUID tenantId, UUID batchId, String eventType,
                              String previousState, String newState, UUID actorId, String reason) {
        this.tenantId = tenantId;
        this.batchId = batchId;
        this.eventType = eventType;
        this.previousState = previousState;
        this.newState = newState;
        this.actorId = actorId;
        this.reason = reason;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getBatchId() { return batchId; }
    public String getEventType() { return eventType; }
    public String getPreviousState() { return previousState; }
    public String getNewState() { return newState; }
    public UUID getActorId() { return actorId; }
    public Instant getEventTime() { return eventTime; }
    public String getReason() { return reason; }
}
