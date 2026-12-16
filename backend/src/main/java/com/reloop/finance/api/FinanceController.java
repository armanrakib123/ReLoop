package com.reloop.finance.api;

import com.reloop.finance.application.FinanceService;
import com.reloop.finance.domain.LedgerAccount;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    public record ReverseDto(String reason) {}

    @GetMapping("/ledger")
    public List<FinanceService.JournalEntryView> ledger() {
        return financeService.listLedger();
    }

    @GetMapping("/accounts")
    public List<LedgerAccount> accounts() {
        return financeService.listAccounts();
    }

    @PostMapping("/settlements/contract/{contractId}")
    public FinanceService.JournalEntryView settleContract(
            @PathVariable UUID contractId,
            @RequestBody(required = false) FinanceService.SettleContractDto dto) {
        return financeService.settleContract(contractId, dto != null ? dto.logisticsFee() : BigDecimal.ZERO);
    }

    @PostMapping("/journal-entries/{entryId}/reverse")
    public FinanceService.JournalEntryView reverse(@PathVariable UUID entryId, @RequestBody ReverseDto dto) {
        return financeService.reverseJournalEntry(entryId, dto.reason());
    }
}
