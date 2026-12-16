package com.reloop.inventory.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    private String city;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal capacityKg;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Warehouse() {}

    public Warehouse(UUID organizationId, String name, String city, BigDecimal capacityKg) {
        this.organizationId = organizationId;
        this.name = name;
        this.city = city;
        this.capacityKg = capacityKg;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public BigDecimal getCapacityKg() { return capacityKg; }
    public Instant getCreatedAt() { return createdAt; }
}
