package com.reloop.audit.application;

import com.reloop.audit.domain.AuditLog;
import com.reloop.audit.infrastructure.AuditLogRepository;
import com.reloop.common.CurrentUser;
import com.reloop.common.SecurityContextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(UUID orgId, UUID actorUserId, String action, String entityType, String entityId, String details) {
        auditLogRepository.save(new AuditLog(orgId, actorUserId, action, entityType, entityId, details));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (user.platformAdmin()) {
            return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
        }
        return auditLogRepository.findTop100ByOrganizationIdOrderByCreatedAtDesc(user.activeOrganizationId());
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getEntityHistory(String entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtAsc(entityType, entityId);
    }
}
