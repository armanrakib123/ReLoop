package com.reloop.waste.infrastructure;

import com.reloop.waste.domain.MaterialBatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MaterialBatchEventRepository extends JpaRepository<MaterialBatchEvent, UUID> {
    List<MaterialBatchEvent> findByBatchIdOrderByEventTimeAsc(UUID batchId);
}
