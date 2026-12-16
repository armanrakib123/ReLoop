package com.reloop.finance.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class LedgerAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID organizationId;

    @Column(nullable = false, unique = true, length = 64)
    private String accountCode;

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false, length = 30)
    private String accountType; // ASSET, LIABILITY, REVENUE, EXPENSE, ESCROW

    protected LedgerAccount() {}

    public LedgerAccount(UUID organizationId, String accountCode, String accountName, String accountType) {
        this.organizationId = organizationId;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getAccountCode() { return accountCode; }
    public String getAccountName() { return accountName; }
    public String getAccountType() { return accountType; }
}
