package com.reloop.logistics.api;

import com.reloop.logistics.application.LogisticsService;
import com.reloop.logistics.domain.Shipment;
import com.reloop.logistics.domain.WeighbridgeRecord;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
public class LogisticsController {

    private final LogisticsService logisticsService;

    public LogisticsController(LogisticsService logisticsService) {
        this.logisticsService = logisticsService;
    }

    @GetMapping
    public List<Shipment> list() {
        return logisticsService.listAll();
    }

    @PostMapping
    public Shipment create(@RequestBody LogisticsService.CreateShipmentDto dto) {
        return logisticsService.createShipment(dto);
    }

    @PostMapping("/{id}/assign-driver")
    public Shipment assignDriver(@PathVariable UUID id, @RequestBody LogisticsService.AssignDriverDto dto) {
        return logisticsService.assignDriver(id, dto);
    }

    @PostMapping("/{id}/dispatch")
    public Shipment dispatch(@PathVariable UUID id, @RequestBody LogisticsService.DispatchDto dto) {
        return logisticsService.dispatch(id, dto);
    }

    @PostMapping("/{id}/location")
    public Shipment updateLocation(@PathVariable UUID id, @RequestBody LogisticsService.LocationDto dto) {
        return logisticsService.updateLocation(id, dto);
    }

    @PostMapping("/{id}/deliver")
    public Shipment deliver(@PathVariable UUID id, @RequestBody LogisticsService.DeliverDto dto) {
        return logisticsService.deliver(id, dto);
    }

    @GetMapping("/{id}/weighbridge")
    public List<WeighbridgeRecord> weighbridge(@PathVariable UUID id) {
        return logisticsService.getWeighbridgeRecords(id);
    }
}
