package com.reloop.compliance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "disputes")
public class DisputeCase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    private UUID shipmentId;
    private UUID contractId;

    @Column(nullable = false, length = 50)
    private String disputeType; // WEIGHT_DISPUTE, QUALITY_DISPUTE, PAYMENT_DISPUTE, DELIVERY_DISPUTE

    @Column(columnDefinition = "TEXT", nullable = false)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(nullable = false, length = 30)
    private String status = "OPEN"; // OPEN, UNDER_MEDIATION, RESOLVED, APPEALED

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant resolvedAt;

    protected DisputeCase() {}

    public DisputeCase(UUID organizationId, UUID shipmentId, UUID contractId, String disputeType, String summary) {
        this.organizationId = organizationId;
        this.shipmentId = shipmentId;
        this.contractId = contractId;
        this.disputeType = disputeType;
        this.summary = summary;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getShipmentId() { return shipmentId; }
    public UUID getContractId() { return contractId; }
    public String getDisputeType() { return disputeType; }
    public String getSummary() { return summary; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
}
