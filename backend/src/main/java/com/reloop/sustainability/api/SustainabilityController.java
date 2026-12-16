package com.reloop.sustainability.api;

import com.reloop.sustainability.application.SustainabilityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sustainability")
public class SustainabilityController {

    private final SustainabilityService sustainabilityService;

    public SustainabilityController(SustainabilityService sustainabilityService) {
        this.sustainabilityService = sustainabilityService;
    }

    @GetMapping("/impact")
    public SustainabilityService.CircularityReport getImpact() {
        return sustainabilityService.computeCircularityReport();
    }
}
