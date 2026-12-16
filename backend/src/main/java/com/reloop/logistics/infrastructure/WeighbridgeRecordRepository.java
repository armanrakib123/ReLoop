package com.reloop.logistics.infrastructure;

import com.reloop.logistics.domain.WeighbridgeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WeighbridgeRecordRepository extends JpaRepository<WeighbridgeRecord, UUID> {
    List<WeighbridgeRecord> findByShipmentIdOrderByRecordedAtAsc(UUID shipmentId);
}
