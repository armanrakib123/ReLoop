package com.reloop.compliance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "safety_incidents")
public class SafetyIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 30)
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String correctiveAction;

    @Column(nullable = false, length = 30)
    private String status = "OPEN";

    @Column(nullable = false)
    private UUID reportedBy;

    @Column(nullable = false)
    private Instant reportedAt = Instant.now();

    protected SafetyIncident() {}

    public SafetyIncident(UUID organizationId, String title, String severity, String description, UUID reportedBy) {
        this.organizationId = organizationId;
        this.title = title;
        this.severity = severity;
        this.description = description;
        this.reportedBy = reportedBy;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getTitle() { return title; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public String getCorrectiveAction() { return correctiveAction; }
    public void setCorrectiveAction(String correctiveAction) { this.correctiveAction = correctiveAction; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getReportedBy() { return reportedBy; }
    public Instant getReportedAt() { return reportedAt; }
}
