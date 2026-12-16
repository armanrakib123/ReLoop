package com.reloop.recycling.infrastructure;

import com.reloop.recycling.domain.BatchGenealogyEdge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BatchGenealogyRepository extends JpaRepository<BatchGenealogyEdge, UUID> {
    List<BatchGenealogyEdge> findByParentBatchId(UUID parentBatchId);
    List<BatchGenealogyEdge> findByChildBatchId(UUID childBatchId);
}
