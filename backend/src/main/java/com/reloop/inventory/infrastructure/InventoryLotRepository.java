package com.reloop.inventory.infrastructure;

import com.reloop.inventory.domain.InventoryLot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryLotRepository extends JpaRepository<InventoryLot, UUID> {
    List<InventoryLot> findByOrganizationIdOrderByReceivedAtDesc(UUID organizationId);
}
