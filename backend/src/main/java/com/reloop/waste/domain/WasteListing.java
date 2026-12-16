package com.reloop.waste.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "waste_listings")
public class WasteListing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false, unique = true, length = 64)
    private String listingCode;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private MaterialCategory materialCategory;

    private String materialGrade = "STANDARD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private HazardLevel hazardLevel = HazardLevel.LOW;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal totalQuantityKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal availableQuantityKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal reservedQuantityKg = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal expectedPricePerKg;

    @Column(nullable = false, length = 10)
    private String currency = "BDT";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MaterialLifecycleState lifecycleState = MaterialLifecycleState.CREATED;

    private String city;
    private Double latitude;
    private Double longitude;
    private String qrCodeToken;
    private String aiSuggestedRoute;
    private boolean qualityApproved = false;
    private boolean workflowApproved = false;
    private boolean recurring = false;

    @Version
    private Long version = 0L;

    @Column(nullable = false)
    private UUID createdBy;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected WasteListing() {}

    public WasteListing(UUID organizationId, String listingCode, String title, String description,
                        MaterialCategory materialCategory, String materialGrade, HazardLevel hazardLevel,
                        BigDecimal totalQuantityKg, BigDecimal expectedPricePerKg, String currency,
                        String city, Double latitude, Double longitude, boolean recurring, UUID createdBy) {
        this.organizationId = organizationId;
        this.listingCode = listingCode;
        this.title = title;
        this.description = description;
        this.materialCategory = materialCategory;
        this.materialGrade = materialGrade != null ? materialGrade : "STANDARD";
        this.hazardLevel = hazardLevel != null ? hazardLevel : HazardLevel.LOW;
        this.totalQuantityKg = totalQuantityKg;
        this.availableQuantityKg = totalQuantityKg;
        this.expectedPricePerKg = expectedPricePerKg;
        this.currency = currency != null ? currency : "BDT";
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recurring = recurring;
        this.qrCodeToken = "RLP-QR-" + listingCode;
        this.createdBy = createdBy;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getListingCode() { return listingCode; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public MaterialCategory getMaterialCategory() { return materialCategory; }
    public void setMaterialCategory(MaterialCategory materialCategory) { this.materialCategory = materialCategory; }
    public String getMaterialGrade() { return materialGrade; }
    public void setMaterialGrade(String materialGrade) { this.materialGrade = materialGrade; }
    public HazardLevel getHazardLevel() { return hazardLevel; }
    public void setHazardLevel(HazardLevel hazardLevel) { this.hazardLevel = hazardLevel; }
    public BigDecimal getTotalQuantityKg() { return totalQuantityKg; }
    public BigDecimal getAvailableQuantityKg() { return availableQuantityKg; }
    public void setAvailableQuantityKg(BigDecimal availableQuantityKg) { this.availableQuantityKg = availableQuantityKg; }
    public BigDecimal getReservedQuantityKg() { return reservedQuantityKg; }
    public void setReservedQuantityKg(BigDecimal reservedQuantityKg) { this.reservedQuantityKg = reservedQuantityKg; }
    public BigDecimal getExpectedPricePerKg() { return expectedPricePerKg; }
    public String getCurrency() { return currency; }
    public MaterialLifecycleState getLifecycleState() { return lifecycleState; }
    public void setLifecycleState(MaterialLifecycleState lifecycleState) { this.lifecycleState = lifecycleState; }
    public String getCity() { return city; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getQrCodeToken() { return qrCodeToken; }
    public String getAiSuggestedRoute() { return aiSuggestedRoute; }
    public void setAiSuggestedRoute(String aiSuggestedRoute) { this.aiSuggestedRoute = aiSuggestedRoute; }
    public boolean isQualityApproved() { return qualityApproved; }
    public void setQualityApproved(boolean qualityApproved) { this.qualityApproved = qualityApproved; }
    public boolean isWorkflowApproved() { return workflowApproved; }
    public void setWorkflowApproved(boolean workflowApproved) { this.workflowApproved = workflowApproved; }
    public boolean isRecurring() { return recurring; }
    public UUID getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
