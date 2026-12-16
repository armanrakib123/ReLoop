package com.reloop.iot.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID deviceId;

    @Column(nullable = false)
    private String metricName;

    @Column(nullable = false)
    private Double metricValue;

    @Column(nullable = false)
    private String unit;

    private boolean thresholdAlertTriggered = false;

    @Column(nullable = false)
    private Instant recordedAt = Instant.now();

    protected SensorReading() {}

    public SensorReading(UUID deviceId, String metricName, Double metricValue, String unit, boolean thresholdAlertTriggered) {
        this.deviceId = deviceId;
        this.metricName = metricName;
        this.metricValue = metricValue;
        this.unit = unit;
        this.thresholdAlertTriggered = thresholdAlertTriggered;
    }

    public UUID getId() { return id; }
    public UUID getDeviceId() { return deviceId; }
    public String getMetricName() { return metricName; }
    public Double getMetricValue() { return metricValue; }
    public String getUnit() { return unit; }
    public boolean isThresholdAlertTriggered() { return thresholdAlertTriggered; }
    public Instant getRecordedAt() { return recordedAt; }
}
