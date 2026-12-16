package com.reloop.iot.api;

import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.iot.domain.IoTDevice;
import com.reloop.iot.domain.SensorReading;
import com.reloop.iot.infrastructure.IoTDeviceRepository;
import com.reloop.iot.infrastructure.SensorReadingRepository;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/iot")
public class IoTController {

    private final IoTDeviceRepository deviceRepo;
    private final SensorReadingRepository readingRepo;

    public IoTController(IoTDeviceRepository deviceRepo, SensorReadingRepository readingRepo) {
        this.deviceRepo = deviceRepo;
        this.readingRepo = readingRepo;
    }

    public record RegisterDeviceDto(String deviceCode, String deviceType, String locationName, Double alertThresholdMax) {}
    public record TelemetryDto(String deviceCode, String metricName, Double metricValue, String unit) {}

    @GetMapping("/devices")
    public List<IoTDevice> listDevices() {
        return deviceRepo.findAll();
    }

    @PostMapping("/devices")
    public IoTDevice register(@RequestBody RegisterDeviceDto dto) {
        return deviceRepo.save(new IoTDevice(
                SecurityContextUtil.requireActiveOrganizationId(),
                dto.deviceCode(), dto.deviceType(), dto.locationName(), dto.alertThresholdMax()));
    }

    @PostMapping("/telemetry")
    public SensorReading ingest(@RequestBody TelemetryDto dto) {
        IoTDevice device = deviceRepo.findByDeviceCode(dto.deviceCode())
                .orElseThrow(() -> new ResourceNotFoundException("IoT device not registered: " + dto.deviceCode()));
        device.setLastHeartbeatAt(Instant.now());
        deviceRepo.save(device);
        boolean alert = device.getAlertThresholdMax() != null && dto.metricValue() > device.getAlertThresholdMax();
        return readingRepo.save(new SensorReading(device.getId(), dto.metricName(), dto.metricValue(), dto.unit(), alert));
    }

    @GetMapping("/telemetry")
    public List<SensorReading> recentReadings() {
        return readingRepo.findTop50ByOrderByRecordedAtDesc();
    }
}
