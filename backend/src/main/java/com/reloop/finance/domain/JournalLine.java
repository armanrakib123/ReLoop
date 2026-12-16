package com.reloop.finance.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "journal_lines")
public class JournalLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID journalEntryId;

    @Column(nullable = false)
    private UUID accountId;

    @Column(nullable = false, length = 64)
    private String accountCode;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal debit = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal credit = BigDecimal.ZERO;

    protected JournalLine() {}

    public JournalLine(UUID journalEntryId, UUID accountId, String accountCode, BigDecimal debit, BigDecimal credit) {
        this.journalEntryId = journalEntryId;
        this.accountId = accountId;
        this.accountCode = accountCode;
        this.debit = debit != null ? debit : BigDecimal.ZERO;
        this.credit = credit != null ? credit : BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public UUID getJournalEntryId() { return journalEntryId; }
    public UUID getAccountId() { return accountId; }
    public String getAccountCode() { return accountCode; }
    public BigDecimal getDebit() { return debit; }
    public BigDecimal getCredit() { return credit; }
}
