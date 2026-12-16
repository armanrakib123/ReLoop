package com.reloop.iot.infrastructure;

import com.reloop.iot.domain.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SensorReadingRepository extends JpaRepository<SensorReading, UUID> {
    List<SensorReading> findTop50ByOrderByRecordedAtDesc();
}
