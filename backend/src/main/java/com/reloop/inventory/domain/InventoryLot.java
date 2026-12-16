package com.reloop.inventory.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_lots")
public class InventoryLot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private UUID warehouseId;

    @Column(nullable = false, unique = true)
    private String lotCode;

    @Column(nullable = false)
    private String materialName;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantityKg;

    private String storageBin;

    @Column(nullable = false)
    private Instant receivedAt = Instant.now();

    protected InventoryLot() {}

    public InventoryLot(UUID organizationId, UUID warehouseId, String lotCode, String materialName,
                        BigDecimal quantityKg, String storageBin) {
        this.organizationId = organizationId;
        this.warehouseId = warehouseId;
        this.lotCode = lotCode;
        this.materialName = materialName;
        this.quantityKg = quantityKg;
        this.storageBin = storageBin;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getWarehouseId() { return warehouseId; }
    public String getLotCode() { return lotCode; }
    public String getMaterialName() { return materialName; }
    public BigDecimal getQuantityKg() { return quantityKg; }
    public String getStorageBin() { return storageBin; }
    public Instant getReceivedAt() { return receivedAt; }
}
