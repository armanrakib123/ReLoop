package com.reloop.finance.infrastructure;

import com.reloop.finance.domain.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    Optional<JournalEntry> findByReferenceId(String referenceId);
    List<JournalEntry> findAllByOrderByPostedAtDesc();
}
