package com.reloop.finance.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceConflictException;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.contract.domain.DigitalContract;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.finance.domain.JournalEntry;
import com.reloop.finance.domain.JournalLine;
import com.reloop.finance.domain.LedgerAccount;
import com.reloop.finance.infrastructure.JournalEntryRepository;
import com.reloop.finance.infrastructure.JournalLineRepository;
import com.reloop.finance.infrastructure.LedgerAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class FinanceService {

    private final LedgerAccountRepository accountRepo;
    private final JournalEntryRepository entryRepo;
    private final JournalLineRepository lineRepo;
    private final DigitalContractRepository contractRepo;
    private final AuditService auditService;
    private final BigDecimal commissionRate;
    private final BigDecimal vatRate;

    public FinanceService(LedgerAccountRepository accountRepo,
                          JournalEntryRepository entryRepo,
                          JournalLineRepository lineRepo,
                          DigitalContractRepository contractRepo,
                          AuditService auditService,
                          @Value("${reloop.finance.platform-commission-rate:0.03}") BigDecimal commissionRate,
                          @Value("${reloop.finance.vat-rate:0.05}") BigDecimal vatRate) {
        this.accountRepo = accountRepo;
        this.entryRepo = entryRepo;
        this.lineRepo = lineRepo;
        this.contractRepo = contractRepo;
        this.auditService = auditService;
        this.commissionRate = commissionRate;
        this.vatRate = vatRate;
    }

    public record LineDraft(String accountCode, BigDecimal debit, BigDecimal credit) {}
    public record JournalEntryView(JournalEntry entry, List<JournalLine> lines, BigDecimal totalDebit, BigDecimal totalCredit) {}
    public record SettleContractDto(BigDecimal logisticsFee) {}

    @Transactional
    public JournalEntryView postBalancedEntry(String referenceId, String description, UUID reversalOfId, List<LineDraft> drafts) {
        if (entryRepo.findByReferenceId(referenceId).isPresent()) {
            throw new ResourceConflictException("Duplicate idempotent journal reference: " + referenceId);
        }
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (LineDraft d : drafts) {
            totalDebit = totalDebit.add(d.debit() != null ? d.debit() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(d.credit() != null ? d.credit() : BigDecimal.ZERO);
        }
        if (totalDebit.compareTo(totalCredit) != 0 || totalDebit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Double-entry ledger invariant violated: totalDebit="
                    + totalDebit + " must equal totalCredit=" + totalCredit);
        }

        JournalEntry entry = entryRepo.save(new JournalEntry(referenceId, description, reversalOfId));
        List<JournalLine> lines = new ArrayList<>();
        for (LineDraft d : drafts) {
            LedgerAccount account = ensureSystemAccount(d.accountCode());
            lines.add(lineRepo.save(new JournalLine(
                    entry.getId(), account.getId(), account.getAccountCode(), d.debit(), d.credit())));
        }
        return new JournalEntryView(entry, lines, totalDebit, totalCredit);
    }

    @Transactional
    public JournalEntryView settleContract(UUID contractId, BigDecimal logisticsFee) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        DigitalContract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + contractId));

        String ref = "SETTLE-" + contract.getContractNumber();
        BigDecimal gross = contract.getTotalValue().setScale(2, RoundingMode.HALF_UP);
        BigDecimal commission = gross.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal vat = commission.multiply(vatRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal logistics = logisticsFee != null ? logisticsFee.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal sellerNet = gross.subtract(commission).subtract(vat).subtract(logistics);

        if (sellerNet.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Settlement deductions exceed contract total value");
        }

        List<LineDraft> lines = new ArrayList<>();
        lines.add(new LineDraft("ESCROW_CLEARING", gross, BigDecimal.ZERO));
        lines.add(new LineDraft("SELLER_PAYABLE", BigDecimal.ZERO, sellerNet));
        lines.add(new LineDraft("PLATFORM_REVENUE", BigDecimal.ZERO, commission));
        lines.add(new LineDraft("TAX_VAT_PAYABLE", BigDecimal.ZERO, vat));
        if (logistics.compareTo(BigDecimal.ZERO) > 0) {
            lines.add(new LineDraft("LOGISTICS_PAYABLE", BigDecimal.ZERO, logistics));
        }

        JournalEntryView view = postBalancedEntry(ref,
                "Settlement for contract " + contract.getContractNumber() + " (Gross=" + gross + " " + contract.getCurrency() + ")",
                null, lines);

        contract.setStatus("COMPLETED");
        contractRepo.save(contract);
        auditService.record(actor.activeOrganizationId(), actor.userId(), "CONTRACT_SETTLED",
                "JournalEntry", view.entry().getId().toString(), ref);
        return view;
    }

    @Transactional
    public JournalEntryView reverseJournalEntry(UUID entryId, String reason) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        JournalEntry original = entryRepo.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Journal entry not found: " + entryId));
        List<JournalLine> origLines = lineRepo.findByJournalEntryId(entryId);
        List<LineDraft> reversed = origLines.stream()
                .map(l -> new LineDraft(l.getAccountCode(), l.getCredit(), l.getDebit()))
                .toList();
        String ref = "REV-" + original.getReferenceId() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        JournalEntryView view = postBalancedEntry(ref,
                "Reversal of " + original.getReferenceId() + ": " + reason, original.getId(), reversed);
        auditService.record(actor.activeOrganizationId(), actor.userId(), "JOURNAL_REVERSED",
                "JournalEntry", view.entry().getId().toString(), reason);
        return view;
    }

    @Transactional(readOnly = true)
    public List<JournalEntryView> listLedger() {
        return entryRepo.findAllByOrderByPostedAtDesc().stream()
                .map(e -> {
                    List<JournalLine> lines = lineRepo.findByJournalEntryId(e.getId());
                    BigDecimal d = lines.stream().map(JournalLine::getDebit).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal c = lines.stream().map(JournalLine::getCredit).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new JournalEntryView(e, lines, d, c);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LedgerAccount> listAccounts() {
        return accountRepo.findAll();
    }

    private LedgerAccount ensureSystemAccount(String code) {
        return accountRepo.findByAccountCode(code).orElseGet(() -> {
            String type = switch (code) {
                case "ESCROW_CLEARING", "BUYER_WALLET" -> "ESCROW";
                case "PLATFORM_REVENUE" -> "REVENUE";
                default -> "LIABILITY";
            };
            return accountRepo.save(new LedgerAccount(null, code, code.replace('_', ' '), type));
        });
    }
}
