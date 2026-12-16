package com.reloop.workflow.api;

import com.reloop.workflow.application.WorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    public record DecisionDto(boolean approve, String comment) {}

    @GetMapping
    public List<WorkflowService.WorkflowDetail> list() {
        return workflowService.listWorkflows();
    }

    @PostMapping("/{workflowId}/steps/{stepId}/decide")
    public WorkflowService.WorkflowDetail decide(@PathVariable UUID workflowId,
                                                 @PathVariable UUID stepId,
                                                 @RequestBody DecisionDto dto) {
        return workflowService.decideStep(workflowId, stepId, dto.approve(), dto.comment());
    }
}
