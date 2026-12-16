package com.reloop.contract.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contracts")
public class DigitalContract {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String contractNumber;

    @Column(nullable = false)
    private UUID listingId;

    @Column(nullable = false)
    private UUID sellerOrgId;

    @Column(nullable = false)
    private UUID buyerOrgId;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal agreedQuantityKg;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalValue;

    @Column(nullable = false, length = 10)
    private String currency = "BDT";

    private String deliveryTerms = "EXW_FACTORY_PICKUP";
    private String paymentTerms = "ESCROW_ON_DELIVERY_VERIFICATION";

    private boolean sellerSigned = false;
    private boolean buyerSigned = false;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT"; // DRAFT, ACTIVE_SIGNED, IN_EXECUTION, COMPLETED, CANCELLED

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected DigitalContract() {}

    public DigitalContract(String contractNumber, UUID listingId, UUID sellerOrgId, UUID buyerOrgId,
                           BigDecimal agreedQuantityKg, BigDecimal unitPrice, String currency,
                           String deliveryTerms, String paymentTerms) {
        this.contractNumber = contractNumber;
        this.listingId = listingId;
        this.sellerOrgId = sellerOrgId;
        this.buyerOrgId = buyerOrgId;
        this.agreedQuantityKg = agreedQuantityKg;
        this.unitPrice = unitPrice;
        this.totalValue = agreedQuantityKg.multiply(unitPrice);
        this.currency = currency != null ? currency : "BDT";
        if (deliveryTerms != null) this.deliveryTerms = deliveryTerms;
        if (paymentTerms != null) this.paymentTerms = paymentTerms;
    }

    public UUID getId() { return id; }
    public String getContractNumber() { return contractNumber; }
    public UUID getListingId() { return listingId; }
    public UUID getSellerOrgId() { return sellerOrgId; }
    public UUID getBuyerOrgId() { return buyerOrgId; }
    public BigDecimal getAgreedQuantityKg() { return agreedQuantityKg; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalValue() { return totalValue; }
    public String getCurrency() { return currency; }
    public String getDeliveryTerms() { return deliveryTerms; }
    public String getPaymentTerms() { return paymentTerms; }
    public boolean isSellerSigned() { return sellerSigned; }
    public void setSellerSigned(boolean sellerSigned) { this.sellerSigned = sellerSigned; }
    public boolean isBuyerSigned() { return buyerSigned; }
    public void setBuyerSigned(boolean buyerSigned) { this.buyerSigned = buyerSigned; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
