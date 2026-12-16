package com.reloop.recycling.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "batch_genealogy")
public class BatchGenealogyEdge {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID parentBatchId;

    @Column(nullable = false)
    private UUID childBatchId;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal consumedQuantityKg;

    @Column(nullable = false, length = 40)
    private String transformationType; // RECYCLE, SPLIT, MERGE, REFINE

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected BatchGenealogyEdge() {}

    public BatchGenealogyEdge(UUID parentBatchId, UUID childBatchId, BigDecimal consumedQuantityKg, String transformationType) {
        this.parentBatchId = parentBatchId;
        this.childBatchId = childBatchId;
        this.consumedQuantityKg = consumedQuantityKg;
        this.transformationType = transformationType;
    }

    public UUID getId() { return id; }
    public UUID getParentBatchId() { return parentBatchId; }
    public UUID getChildBatchId() { return childBatchId; }
    public BigDecimal getConsumedQuantityKg() { return consumedQuantityKg; }
    public String getTransformationType() { return transformationType; }
    public Instant getCreatedAt() { return createdAt; }
}
