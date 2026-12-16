package com.reloop.recycling.infrastructure;

import com.reloop.recycling.domain.ProcessingBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProcessingBatchRepository extends JpaRepository<ProcessingBatch, UUID> {
    List<ProcessingBatch> findByRecyclerOrgIdOrderByProcessedAtDesc(UUID recyclerOrgId);
}
