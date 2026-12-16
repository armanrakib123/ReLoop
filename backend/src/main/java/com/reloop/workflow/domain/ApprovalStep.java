package com.reloop.workflow.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_steps")
public class ApprovalStep {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID workflowInstanceId;

    @Column(nullable = false)
    private int stepOrder;

    @Column(nullable = false, length = 80)
    private String requiredRole;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    private UUID decidedBy;

    @Column(columnDefinition = "TEXT")
    private String comment;

    private Instant slaDeadline;
    private Instant decidedAt;

    protected ApprovalStep() {}

    public ApprovalStep(UUID workflowInstanceId, int stepOrder, String requiredRole, Instant slaDeadline) {
        this.workflowInstanceId = workflowInstanceId;
        this.stepOrder = stepOrder;
        this.requiredRole = requiredRole;
        this.slaDeadline = slaDeadline;
    }

    public UUID getId() { return id; }
    public UUID getWorkflowInstanceId() { return workflowInstanceId; }
    public int getStepOrder() { return stepOrder; }
    public String getRequiredRole() { return requiredRole; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getDecidedBy() { return decidedBy; }
    public void setDecidedBy(UUID decidedBy) { this.decidedBy = decidedBy; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Instant getSlaDeadline() { return slaDeadline; }
    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
}
