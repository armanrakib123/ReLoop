package com.reloop.digitalpassport.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "material_passports")
public class MaterialPassport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String passportCode;

    @Column(nullable = false)
    private UUID batchId;

    private UUID listingId;

    @Column(nullable = false)
    private UUID issuerOrgId;

    @Column(nullable = false)
    private String materialName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String provenanceSummary;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal carbonAvoidedKg;

    private String methodologyVersion = "ISO-14064-RELOOP-v1.2";

    @Column(nullable = false)
    private boolean revoked = false;

    private String revocationReason;

    @Column(nullable = false)
    private Instant issuedAt = Instant.now();

    protected MaterialPassport() {}

    public MaterialPassport(String passportCode, UUID batchId, UUID listingId, UUID issuerOrgId,
                            String materialName, String provenanceSummary, BigDecimal carbonAvoidedKg) {
        this.passportCode = passportCode;
        this.batchId = batchId;
        this.listingId = listingId;
        this.issuerOrgId = issuerOrgId;
        this.materialName = materialName;
        this.provenanceSummary = provenanceSummary;
        this.carbonAvoidedKg = carbonAvoidedKg;
    }

    public UUID getId() { return id; }
    public String getPassportCode() { return passportCode; }
    public UUID getBatchId() { return batchId; }
    public UUID getListingId() { return listingId; }
    public UUID getIssuerOrgId() { return issuerOrgId; }
    public String getMaterialName() { return materialName; }
    public String getProvenanceSummary() { return provenanceSummary; }
    public BigDecimal getCarbonAvoidedKg() { return carbonAvoidedKg; }
    public String getMethodologyVersion() { return methodologyVersion; }
    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }
    public String getRevocationReason() { return revocationReason; }
    public void setRevocationReason(String revocationReason) { this.revocationReason = revocationReason; }
    public Instant getIssuedAt() { return issuedAt; }
}
