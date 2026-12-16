package com.reloop.marketplace.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "marketplace_offers")
public class MarketplaceOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID listingId;

    @Column(nullable = false)
    private UUID buyerOrgId;

    @Column(nullable = false)
    private UUID buyerUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OfferType offerType = OfferType.BUYER_OFFER;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantityKg;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerKg;

    @Column(nullable = false, length = 30)
    private String status = "SUBMITTED"; // SUBMITTED, COUNTERED, ACCEPTED, REJECTED, EXPIRED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected MarketplaceOffer() {}

    public MarketplaceOffer(UUID listingId, UUID buyerOrgId, UUID buyerUserId, OfferType offerType,
                            BigDecimal quantityKg, BigDecimal pricePerKg, String notes) {
        this.listingId = listingId;
        this.buyerOrgId = buyerOrgId;
        this.buyerUserId = buyerUserId;
        this.offerType = offerType != null ? offerType : OfferType.BUYER_OFFER;
        this.quantityKg = quantityKg;
        this.pricePerKg = pricePerKg;
        this.notes = notes;
    }

    public UUID getId() { return id; }
    public UUID getListingId() { return listingId; }
    public UUID getBuyerOrgId() { return buyerOrgId; }
    public UUID getBuyerUserId() { return buyerUserId; }
    public OfferType getOfferType() { return offerType; }
    public void setOfferType(OfferType offerType) { this.offerType = offerType; }
    public BigDecimal getQuantityKg() { return quantityKg; }
    public BigDecimal getPricePerKg() { return pricePerKg; }
    public void setPricePerKg(BigDecimal pricePerKg) { this.pricePerKg = pricePerKg; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
}
