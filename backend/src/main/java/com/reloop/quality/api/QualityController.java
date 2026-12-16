package com.reloop.quality.api;

import com.reloop.quality.application.QualityService;
import com.reloop.quality.domain.InspectionRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inspections")
public class QualityController {

    private final QualityService qualityService;

    public QualityController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping
    public List<InspectionRequest> list() {
        return qualityService.listAll();
    }

    @PostMapping
    public InspectionRequest create(@RequestBody QualityService.CreateInspectionDto dto) {
        return qualityService.requestInspection(dto);
    }

    @PostMapping("/{id}/results")
    public InspectionRequest submitResults(@PathVariable UUID id, @RequestBody QualityService.SubmitResultsDto dto) {
        return qualityService.submitResults(id, dto);
    }

    @PostMapping("/{id}/approve")
    public InspectionRequest decide(@PathVariable UUID id, @RequestBody QualityService.ApproveDto dto) {
        return qualityService.decideInspection(id, dto);
    }
}
