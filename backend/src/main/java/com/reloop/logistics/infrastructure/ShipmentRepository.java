package com.reloop.logistics.infrastructure;

import com.reloop.logistics.domain.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {
    List<Shipment> findByContractId(UUID contractId);
}
