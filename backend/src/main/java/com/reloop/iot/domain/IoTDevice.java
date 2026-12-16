package com.reloop.iot.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "iot_devices")
public class IoTDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false, unique = true, length = 80)
    private String deviceCode;

    @Column(nullable = false)
    private String deviceType; // WEIGHBRIDGE, TEMP_HUMIDITY_SENSOR, ENERGY_METER, STORAGE_LEVEL

    private String locationName;
    private Double alertThresholdMax;
    private String status = "ONLINE";
    private Instant lastHeartbeatAt = Instant.now();

    protected IoTDevice() {}

    public IoTDevice(UUID organizationId, String deviceCode, String deviceType, String locationName, Double alertThresholdMax) {
        this.organizationId = organizationId;
        this.deviceCode = deviceCode;
        this.deviceType = deviceType;
        this.locationName = locationName;
        this.alertThresholdMax = alertThresholdMax;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getDeviceCode() { return deviceCode; }
    public String getDeviceType() { return deviceType; }
    public String getLocationName() { return locationName; }
    public Double getAlertThresholdMax() { return alertThresholdMax; }
    public String getStatus() { return status; }
    public Instant getLastHeartbeatAt() { return lastHeartbeatAt; }
    public void setLastHeartbeatAt(Instant lastHeartbeatAt) { this.lastHeartbeatAt = lastHeartbeatAt; }
}
