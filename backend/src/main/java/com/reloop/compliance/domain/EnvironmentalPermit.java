package com.reloop.compliance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "permits")
public class EnvironmentalPermit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false, unique = true)
    private String permitNumber;

    @Column(nullable = false)
    private String permitType; // HAZARDOUS_TRANSPORT, RECYCLING_FACILITY, BASEL_EXPORT, ISO_14001

    private String jurisdiction;
    private LocalDate validUntil;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected EnvironmentalPermit() {}

    public EnvironmentalPermit(UUID organizationId, String permitNumber, String permitType, String jurisdiction, LocalDate validUntil) {
        this.organizationId = organizationId;
        this.permitNumber = permitNumber;
        this.permitType = permitType;
        this.jurisdiction = jurisdiction;
        this.validUntil = validUntil;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getPermitNumber() { return permitNumber; }
    public String getPermitType() { return permitType; }
    public String getJurisdiction() { return jurisdiction; }
    public LocalDate getValidUntil() { return validUntil; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
