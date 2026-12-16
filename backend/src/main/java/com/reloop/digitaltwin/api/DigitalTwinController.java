package com.reloop.digitaltwin.api;

import com.reloop.digitaltwin.application.DigitalTwinService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/digital-twin")
public class DigitalTwinController {

    private final DigitalTwinService twinService;

    public DigitalTwinController(DigitalTwinService twinService) {
        this.twinService = twinService;
    }

    @PostMapping("/simulate")
    public DigitalTwinService.SimulationResult simulate(@RequestBody DigitalTwinService.SimulationRequest req) {
        return twinService.simulatePlantRun(req);
    }
}
