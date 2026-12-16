package com.reloop.audit.api;

import com.reloop.audit.application.AuditService;
import com.reloop.audit.domain.AuditLog;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/logs")
    public List<AuditLog> getRecentLogs() {
        return auditService.getRecentLogs();
    }

    @GetMapping("/entities/{entityType}/{entityId}")
    public List<AuditLog> getEntityHistory(@PathVariable String entityType, @PathVariable String entityId) {
        return auditService.getEntityHistory(entityType, entityId);
    }
}
