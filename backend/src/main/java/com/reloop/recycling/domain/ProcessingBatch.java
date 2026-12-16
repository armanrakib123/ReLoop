package com.reloop.recycling.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processing_batches")
public class ProcessingBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID recyclerOrgId;

    @Column(nullable = false, unique = true, length = 64)
    private String batchCode;

    @Column(nullable = false)
    private String outputProductName;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal inputQuantityKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal recycledOutputKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal secondaryOutputKg = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal processLossKg = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal yieldPct;

    @Column(precision = 12, scale = 2)
    private BigDecimal energyConsumedKwh;

    @Column(nullable = false)
    private Instant processedAt = Instant.now();

    protected ProcessingBatch() {}

    public ProcessingBatch(UUID recyclerOrgId, String batchCode, String outputProductName,
                           BigDecimal inputQuantityKg, BigDecimal recycledOutputKg,
                           BigDecimal secondaryOutputKg, BigDecimal processLossKg,
                           BigDecimal energyConsumedKwh) {
        this.recyclerOrgId = recyclerOrgId;
        this.batchCode = batchCode;
        this.outputProductName = outputProductName;
        this.inputQuantityKg = inputQuantityKg;
        this.recycledOutputKg = recycledOutputKg;
        this.secondaryOutputKg = secondaryOutputKg != null ? secondaryOutputKg : BigDecimal.ZERO;
        this.processLossKg = processLossKg != null ? processLossKg : BigDecimal.ZERO;
        this.energyConsumedKwh = energyConsumedKwh;
        this.yieldPct = recycledOutputKg
                .multiply(new BigDecimal("100"))
                .divide(inputQuantityKg, 2, RoundingMode.HALF_UP);
    }

    public UUID getId() { return id; }
    public UUID getRecyclerOrgId() { return recyclerOrgId; }
    public String getBatchCode() { return batchCode; }
    public String getOutputProductName() { return outputProductName; }
    public BigDecimal getInputQuantityKg() { return inputQuantityKg; }
    public BigDecimal getRecycledOutputKg() { return recycledOutputKg; }
    public BigDecimal getSecondaryOutputKg() { return secondaryOutputKg; }
    public BigDecimal getProcessLossKg() { return processLossKg; }
    public BigDecimal getYieldPct() { return yieldPct; }
    public BigDecimal getEnergyConsumedKwh() { return energyConsumedKwh; }
    public Instant getProcessedAt() { return processedAt; }
}
