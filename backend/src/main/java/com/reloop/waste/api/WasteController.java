package com.reloop.waste.api;

import com.reloop.waste.application.WasteService;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.WasteListing;
import com.reloop.workflow.application.WorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/waste/listings")
public class WasteController {

    private final WasteService wasteService;

    public WasteController(WasteService wasteService) {
        this.wasteService = wasteService;
    }

    @PostMapping
    public WasteListing create(@RequestBody WasteService.CreateListingRequest req) {
        return wasteService.createListing(req);
    }

    @GetMapping
    public List<WasteListing> listMyOrg() {
        return wasteService.listMyOrganizationListings();
    }

    @GetMapping("/{id}")
    public WasteListing get(@PathVariable UUID id) {
        return wasteService.getListingChecked(id);
    }

    @PostMapping("/{id}/classify")
    public WasteListing classify(@PathVariable UUID id, @RequestBody WasteService.ClassifyRequest req) {
        return wasteService.classifyListing(id, req);
    }

    @PostMapping("/{id}/submit-verification")
    public WorkflowService.WorkflowDetail submitVerification(@PathVariable UUID id) {
        return wasteService.submitForVerification(id);
    }

    @PostMapping("/{id}/publish")
    public WasteListing publish(@PathVariable UUID id) {
        return wasteService.publishListing(id);
    }

    @GetMapping("/{id}/events")
    public List<MaterialBatchEvent> history(@PathVariable UUID id) {
        return wasteService.getHistory(id);
    }
}
