package com.reloop.workflow.infrastructure;

import com.reloop.workflow.domain.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, UUID> {
    List<ApprovalStep> findByWorkflowInstanceIdOrderByStepOrderAsc(UUID workflowInstanceId);
}
