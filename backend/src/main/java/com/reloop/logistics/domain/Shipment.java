package com.reloop.logistics.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String shipmentCode;

    @Column(nullable = false)
    private UUID contractId;

    private UUID logisticsOrgId;
    private String vehiclePlate;
    private String driverName;
    private String driverPhone;

    @Column(precision = 14, scale = 3)
    private BigDecimal originWeightKg;

    @Column(precision = 14, scale = 3)
    private BigDecimal destinationWeightKg;

    @Column(precision = 14, scale = 3)
    private BigDecimal discrepancyKg;

    private Double currentLat;
    private Double currentLng;
    private String proofOfPickupRef;
    private String proofOfDeliveryRef;

    @Column(nullable = false, length = 40)
    private String status = "CREATED"; // CREATED, DRIVER_ASSIGNED, IN_TRANSIT, DELIVERED, WEIGHT_DISPUTED

    private Instant dispatchedAt;
    private Instant deliveredAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Shipment() {}

    public Shipment(String shipmentCode, UUID contractId, UUID logisticsOrgId) {
        this.shipmentCode = shipmentCode;
        this.contractId = contractId;
        this.logisticsOrgId = logisticsOrgId;
    }

    public UUID getId() { return id; }
    public String getShipmentCode() { return shipmentCode; }
    public UUID getContractId() { return contractId; }
    public UUID getLogisticsOrgId() { return logisticsOrgId; }
    public void setLogisticsOrgId(UUID logisticsOrgId) { this.logisticsOrgId = logisticsOrgId; }
    public String getVehiclePlate() { return vehiclePlate; }
    public void setVehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public BigDecimal getOriginWeightKg() { return originWeightKg; }
    public void setOriginWeightKg(BigDecimal originWeightKg) { this.originWeightKg = originWeightKg; }
    public BigDecimal getDestinationWeightKg() { return destinationWeightKg; }
    public void setDestinationWeightKg(BigDecimal destinationWeightKg) { this.destinationWeightKg = destinationWeightKg; }
    public BigDecimal getDiscrepancyKg() { return discrepancyKg; }
    public void setDiscrepancyKg(BigDecimal discrepancyKg) { this.discrepancyKg = discrepancyKg; }
    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }
    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }
    public String getProofOfPickupRef() { return proofOfPickupRef; }
    public void setProofOfPickupRef(String proofOfPickupRef) { this.proofOfPickupRef = proofOfPickupRef; }
    public String getProofOfDeliveryRef() { return proofOfDeliveryRef; }
    public void setProofOfDeliveryRef(String proofOfDeliveryRef) { this.proofOfDeliveryRef = proofOfDeliveryRef; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getDispatchedAt() { return dispatchedAt; }
    public void setDispatchedAt(Instant dispatchedAt) { this.dispatchedAt = dispatchedAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
    public Instant getCreatedAt() { return createdAt; }
}
