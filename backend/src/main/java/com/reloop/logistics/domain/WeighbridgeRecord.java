package com.reloop.logistics.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "weighbridge_records")
public class WeighbridgeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID shipmentId;

    @Column(nullable = false, length = 30)
    private String checkpoint; // ORIGIN, DESTINATION

    @Column(nullable = false, unique = true)
    private String slipNumber;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal grossWeightKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal tareWeightKg;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal netWeightKg;

    @Column(nullable = false)
    private UUID operatorId;

    @Column(nullable = false)
    private Instant recordedAt = Instant.now();

    protected WeighbridgeRecord() {}

    public WeighbridgeRecord(UUID shipmentId, String checkpoint, String slipNumber,
                             BigDecimal grossWeightKg, BigDecimal tareWeightKg, UUID operatorId) {
        this.shipmentId = shipmentId;
        this.checkpoint = checkpoint;
        this.slipNumber = slipNumber;
        this.grossWeightKg = grossWeightKg;
        this.tareWeightKg = tareWeightKg;
        this.netWeightKg = grossWeightKg.subtract(tareWeightKg);
        this.operatorId = operatorId;
    }

    public UUID getId() { return id; }
    public UUID getShipmentId() { return shipmentId; }
    public String getCheckpoint() { return checkpoint; }
    public String getSlipNumber() { return slipNumber; }
    public BigDecimal getGrossWeightKg() { return grossWeightKg; }
    public BigDecimal getTareWeightKg() { return tareWeightKg; }
    public BigDecimal getNetWeightKg() { return netWeightKg; }
    public UUID getOperatorId() { return operatorId; }
    public Instant getRecordedAt() { return recordedAt; }
}
