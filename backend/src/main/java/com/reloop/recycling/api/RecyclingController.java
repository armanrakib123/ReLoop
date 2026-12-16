package com.reloop.recycling.api;

import com.reloop.recycling.application.RecyclingService;
import com.reloop.recycling.domain.ProcessingBatch;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recycling")
public class RecyclingController {

    private final RecyclingService recyclingService;

    public RecyclingController(RecyclingService recyclingService) {
        this.recyclingService = recyclingService;
    }

    @GetMapping("/batches")
    public List<ProcessingBatch> list() {
        return recyclingService.listAll();
    }

    @PostMapping("/batches")
    public ProcessingBatch create(@RequestBody RecyclingService.CreateProcessingBatchDto dto) {
        return recyclingService.createProcessingBatch(dto);
    }

    @GetMapping("/batches/{id}/genealogy")
    public RecyclingService.GenealogyGraph genealogy(@PathVariable UUID id) {
        return recyclingService.getGenealogy(id);
    }
}
