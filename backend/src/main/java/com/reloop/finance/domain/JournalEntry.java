package com.reloop.finance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 120)
    private String referenceId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    private UUID reversalOfId;

    @Column(nullable = false)
    private Instant postedAt = Instant.now();

    protected JournalEntry() {}

    public JournalEntry(String referenceId, String description, UUID reversalOfId) {
        this.referenceId = referenceId;
        this.description = description;
        this.reversalOfId = reversalOfId;
    }

    public UUID getId() { return id; }
    public String getReferenceId() { return referenceId; }
    public String getDescription() { return description; }
    public UUID getReversalOfId() { return reversalOfId; }
    public Instant getPostedAt() { return postedAt; }
}
