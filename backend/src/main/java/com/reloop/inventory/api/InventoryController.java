package com.reloop.inventory.api;

import com.reloop.common.SecurityContextUtil;
import com.reloop.inventory.domain.InventoryLot;
import com.reloop.inventory.domain.Warehouse;
import com.reloop.inventory.infrastructure.InventoryLotRepository;
import com.reloop.inventory.infrastructure.WarehouseRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final WarehouseRepository warehouseRepo;
    private final InventoryLotRepository lotRepo;

    public InventoryController(WarehouseRepository warehouseRepo, InventoryLotRepository lotRepo) {
        this.warehouseRepo = warehouseRepo;
        this.lotRepo = lotRepo;
    }

    public record CreateWarehouseDto(String name, String city, BigDecimal capacityKg) {}
    public record CreateLotDto(UUID warehouseId, String materialName, BigDecimal quantityKg, String storageBin) {}

    @PostMapping("/warehouses")
    public Warehouse createWarehouse(@RequestBody CreateWarehouseDto dto) {
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        return warehouseRepo.save(new Warehouse(orgId, dto.name(), dto.city(), dto.capacityKg()));
    }

    @GetMapping("/warehouses")
    public List<Warehouse> listWarehouses() {
        return warehouseRepo.findByOrganizationId(SecurityContextUtil.requireActiveOrganizationId());
    }

    @PostMapping("/lots")
    public InventoryLot createLot(@RequestBody CreateLotDto dto) {
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        String code = "LOT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return lotRepo.save(new InventoryLot(orgId, dto.warehouseId(), code, dto.materialName(), dto.quantityKg(), dto.storageBin()));
    }

    @GetMapping("/lots")
    public List<InventoryLot> listLots() {
        return lotRepo.findByOrganizationIdOrderByReceivedAtDesc(SecurityContextUtil.requireActiveOrganizationId());
    }
}
