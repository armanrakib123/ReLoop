package com.reloop.workflow.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_instances")
public class ApprovalWorkflowInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false, length = 60)
    private String entityType;

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false, length = 120)
    private String policyName;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected ApprovalWorkflowInstance() {}

    public ApprovalWorkflowInstance(UUID organizationId, String entityType, UUID entityId, String policyName) {
        this.organizationId = organizationId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.policyName = policyName;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getEntityType() { return entityType; }
    public UUID getEntityId() { return entityId; }
    public String getPolicyName() { return policyName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
