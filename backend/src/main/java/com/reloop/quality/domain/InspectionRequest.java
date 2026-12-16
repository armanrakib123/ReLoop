package com.reloop.quality.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inspections")
public class InspectionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private UUID listingId;

    private UUID inspectorId;
    private UUID approverId;

    @Column(precision = 5, scale = 2)
    private BigDecimal contaminationPct;

    @Column(precision = 5, scale = 2)
    private BigDecimal moisturePct;

    private String assignedGrade;
    private String labReportRef;
    private boolean independentReviewRequired = true;

    @Column(nullable = false, length = 30)
    private String status = "REQUESTED"; // REQUESTED, RESULTS_SUBMITTED, APPROVED, REJECTED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected InspectionRequest() {}

    public InspectionRequest(UUID organizationId, UUID listingId, boolean independentReviewRequired, String notes) {
        this.organizationId = organizationId;
        this.listingId = listingId;
        this.independentReviewRequired = independentReviewRequired;
        this.notes = notes;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getListingId() { return listingId; }
    public UUID getInspectorId() { return inspectorId; }
    public void setInspectorId(UUID inspectorId) { this.inspectorId = inspectorId; }
    public UUID getApproverId() { return approverId; }
    public void setApproverId(UUID approverId) { this.approverId = approverId; }
    public BigDecimal getContaminationPct() { return contaminationPct; }
    public void setContaminationPct(BigDecimal contaminationPct) { this.contaminationPct = contaminationPct; }
    public BigDecimal getMoisturePct() { return moisturePct; }
    public void setMoisturePct(BigDecimal moisturePct) { this.moisturePct = moisturePct; }
    public String getAssignedGrade() { return assignedGrade; }
    public void setAssignedGrade(String assignedGrade) { this.assignedGrade = assignedGrade; }
    public String getLabReportRef() { return labReportRef; }
    public void setLabReportRef(String labReportRef) { this.labReportRef = labReportRef; }
    public boolean isIndependentReviewRequired() { return independentReviewRequired; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
}
