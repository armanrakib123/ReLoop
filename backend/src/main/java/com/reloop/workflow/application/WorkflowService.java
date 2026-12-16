package com.reloop.workflow.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.common.TenantAccessDeniedException;
import com.reloop.identity.domain.RoleDefinition;
import com.reloop.waste.domain.HazardLevel;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.WasteListingRepository;
import com.reloop.workflow.domain.ApprovalStep;
import com.reloop.workflow.domain.ApprovalWorkflowInstance;
import com.reloop.workflow.infrastructure.ApprovalStepRepository;
import com.reloop.workflow.infrastructure.ApprovalWorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class WorkflowService {

    private final ApprovalWorkflowRepository workflowRepo;
    private final ApprovalStepRepository stepRepo;
    private final WasteListingRepository listingRepo;
    private final AuditService auditService;

    public WorkflowService(ApprovalWorkflowRepository workflowRepo,
                           ApprovalStepRepository stepRepo,
                           WasteListingRepository listingRepo,
                           AuditService auditService) {
        this.workflowRepo = workflowRepo;
        this.stepRepo = stepRepo;
        this.listingRepo = listingRepo;
        this.auditService = auditService;
    }

    public record WorkflowDetail(ApprovalWorkflowInstance instance, List<ApprovalStep> steps) {}

    @Transactional
    public WorkflowDetail initiateListingApproval(WasteListing listing) {
        Optional<ApprovalWorkflowInstance> existing = workflowRepo.findByEntityTypeAndEntityId("WASTE_LISTING", listing.getId());
        if (existing.isPresent()) {
            return new WorkflowDetail(existing.get(), stepRepo.findByWorkflowInstanceIdOrderByStepOrderAsc(existing.get().getId()));
        }

        List<String> roles = new ArrayList<>();
        roles.add(RoleDefinition.WASTE_MANAGER.name());

        String policyName = "STANDARD_MATERIAL_APPROVAL";
        if (listing.getHazardLevel() == HazardLevel.HIGH || listing.getHazardLevel() == HazardLevel.HAZARDOUS_RESTRICTED) {
            policyName = "HAZARDOUS_MULTI_LEVEL_APPROVAL";
            roles.add(RoleDefinition.SAFETY_OFFICER.name());
            roles.add(RoleDefinition.ENVIRONMENTAL_OFFICER.name());
            roles.add(RoleDefinition.INDEPENDENT_INSPECTOR.name());
        } else if (listing.getHazardLevel() == HazardLevel.MODERATE) {
            policyName = "MODERATE_RISK_APPROVAL";
            roles.add(RoleDefinition.SAFETY_OFFICER.name());
        }

        if (listing.getTotalQuantityKg().compareTo(new BigDecimal("10000")) >= 0) {
            roles.add(RoleDefinition.FACTORY_MANAGER.name());
        }
        BigDecimal estValue = listing.getTotalQuantityKg().multiply(listing.getExpectedPricePerKg());
        if (estValue.compareTo(new BigDecimal("500000")) >= 0) {
            roles.add(RoleDefinition.FINANCE_OFFICER.name());
        }

        ApprovalWorkflowInstance instance = workflowRepo.save(
                new ApprovalWorkflowInstance(listing.getOrganizationId(), "WASTE_LISTING", listing.getId(), policyName));

        List<ApprovalStep> steps = new ArrayList<>();
        int order = 1;
        Instant deadline = Instant.now().plus(48, ChronoUnit.HOURS);
        for (String role : roles) {
            steps.add(stepRepo.save(new ApprovalStep(instance.getId(), order++, role, deadline)));
        }
        return new WorkflowDetail(instance, steps);
    }

    @Transactional(readOnly = true)
    public List<WorkflowDetail> listWorkflows() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        List<ApprovalWorkflowInstance> instances = user.platformAdmin()
                ? workflowRepo.findAll()
                : workflowRepo.findByOrganizationIdOrderByCreatedAtDesc(user.activeOrganizationId());
        return instances.stream()
                .map(i -> new WorkflowDetail(i, stepRepo.findByWorkflowInstanceIdOrderByStepOrderAsc(i.getId())))
                .toList();
    }

    @Transactional
    public WorkflowDetail decideStep(UUID workflowId, UUID stepId, boolean approve, String comment) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        ApprovalWorkflowInstance instance = workflowRepo.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow instance not found: " + workflowId));
        ApprovalStep step = stepRepo.findById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow step not found: " + stepId));

        if (!step.getWorkflowInstanceId().equals(workflowId)) {
            throw new BusinessException("Step does not belong to workflow");
        }
        if (!"PENDING".equals(step.getStatus())) {
            throw new BusinessException("Step already decided: " + step.getStatus());
        }

        boolean isIndependent = RoleDefinition.INDEPENDENT_INSPECTOR.name().equals(step.getRequiredRole());
        if (!isIndependent && !actor.platformAdmin()) {
            SecurityContextUtil.assertOrganizationAccess(instance.getOrganizationId());
        }
        if (!actor.hasAnyRole(step.getRequiredRole(), RoleDefinition.ORGANIZATION_OWNER.name())) {
            throw new TenantAccessDeniedException("Required role " + step.getRequiredRole() + " to approve this step");
        }

        step.setStatus(approve ? "APPROVED" : "REJECTED");
        step.setDecidedBy(actor.userId());
        step.setComment(comment);
        step.setDecidedAt(Instant.now());
        stepRepo.save(step);

        List<ApprovalStep> allSteps = stepRepo.findByWorkflowInstanceIdOrderByStepOrderAsc(workflowId);
        if (!approve) {
            instance.setStatus("REJECTED");
            workflowRepo.save(instance);
            if ("WASTE_LISTING".equals(instance.getEntityType())) {
                listingRepo.findById(instance.getEntityId()).ifPresent(listing -> {
                    if (listing.getLifecycleState() == MaterialLifecycleState.VERIFICATION_PENDING) {
                        MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.REJECTED);
                        listing.setLifecycleState(MaterialLifecycleState.REJECTED);
                        listingRepo.save(listing);
                    }
                });
            }
        } else if (allSteps.stream().allMatch(s -> "APPROVED".equals(s.getStatus()))) {
            instance.setStatus("APPROVED");
            workflowRepo.save(instance);
            if ("WASTE_LISTING".equals(instance.getEntityType())) {
                listingRepo.findById(instance.getEntityId()).ifPresent(listing -> {
                    listing.setWorkflowApproved(true);
                    if (listing.getLifecycleState() == MaterialLifecycleState.VERIFICATION_PENDING
                            && (listing.isQualityApproved() || listing.getHazardLevel() == HazardLevel.LOW)) {
                        MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.VERIFIED);
                        listing.setLifecycleState(MaterialLifecycleState.VERIFIED);
                    }
                    listingRepo.save(listing);
                });
            }
        }

        auditService.record(instance.getOrganizationId(), actor.userId(),
                approve ? "WORKFLOW_STEP_APPROVED" : "WORKFLOW_STEP_REJECTED",
                "ApprovalWorkflowInstance", instance.getId().toString(),
                "Role=" + step.getRequiredRole() + " Comment=" + comment);

        return new WorkflowDetail(instance, allSteps);
    }
}
