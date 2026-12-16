package com.reloop.finance.infrastructure;

import com.reloop.finance.domain.JournalLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JournalLineRepository extends JpaRepository<JournalLine, UUID> {
    List<JournalLine> findByJournalEntryId(UUID journalEntryId);
}
