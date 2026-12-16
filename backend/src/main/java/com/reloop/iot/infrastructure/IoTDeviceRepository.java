package com.reloop.iot.infrastructure;

import com.reloop.iot.domain.IoTDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IoTDeviceRepository extends JpaRepository<IoTDevice, UUID> {
    Optional<IoTDevice> findByDeviceCode(String deviceCode);
    List<IoTDevice> findByOrganizationId(UUID organizationId);
}
