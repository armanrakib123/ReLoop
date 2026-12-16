package com.reloop.contract.api;

import com.reloop.contract.application.ContractService;
import com.reloop.contract.domain.DigitalContract;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    public record CancelDto(String reason) {}

    @GetMapping
    public List<DigitalContract> list() {
        return contractService.listMyContracts();
    }

    @GetMapping("/{id}")
    public DigitalContract get(@PathVariable UUID id) {
        return contractService.getContract(id);
    }

    @PostMapping("/{id}/sign")
    public DigitalContract sign(@PathVariable UUID id) {
        return contractService.signContract(id);
    }

    @PostMapping("/{id}/cancel")
    public DigitalContract cancel(@PathVariable UUID id, @RequestBody(required = false) CancelDto dto) {
        return contractService.cancelContract(id, dto != null ? dto.reason() : "Cancelled by party");
    }
}
