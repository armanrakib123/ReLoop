package com.reloop.workflow.infrastructure;

import com.reloop.workflow.domain.ApprovalWorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflowInstance, UUID> {
    List<ApprovalWorkflowInstance> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<ApprovalWorkflowInstance> findByEntityTypeAndEntityId(String entityType, UUID entityId);
}
