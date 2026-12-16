package com.reloop.offline.api;

import com.reloop.common.CurrentUser;
import com.reloop.common.SecurityContextUtil;
import com.reloop.offline.domain.SyncOperationLog;
import com.reloop.offline.infrastructure.SyncOperationLogRepository;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sync")
public class OfflineSyncController {

    private final SyncOperationLogRepository syncRepo;

    public OfflineSyncController(SyncOperationLogRepository syncRepo) {
        this.syncRepo = syncRepo;
    }

    public record OfflineOpItem(String operationId, String operationType, Instant clientTimestamp, String summary, boolean conflictDetected) {}
    public record BatchSyncRequest(String deviceId, List<OfflineOpItem> operations) {}
    public record OpSyncResult(String operationId, String status, String message) {}
    public record BatchSyncResponse(String deviceId, int appliedCount, int duplicateIgnoredCount, int conflictCount, List<OpSyncResult> results) {}

    @PostMapping("/batch")
    public BatchSyncResponse syncBatch(@RequestBody BatchSyncRequest req) {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();

        int applied = 0;
        int duplicates = 0;
        int conflicts = 0;
        List<OpSyncResult> results = new ArrayList<>();

        for (OfflineOpItem item : req.operations()) {
            if (syncRepo.findByOperationId(item.operationId()).isPresent()) {
                duplicates++;
                results.add(new OpSyncResult(item.operationId(), "DUPLICATE_IGNORED", "Operation already processed idempotently"));
                continue;
            }
            String status = item.conflictDetected() ? "CONFLICT_NEEDS_REVIEW" : "APPLIED";
            if (item.conflictDetected()) {
                conflicts++;
            } else {
                applied++;
            }
            syncRepo.save(new SyncOperationLog(item.operationId(), orgId, user.userId(), item.operationType(), status, item.summary()));
            results.add(new OpSyncResult(item.operationId(), status,
                    item.conflictDetected() ? "Version conflict flagged for human review" : "Synchronized to authoritative server state"));
        }
        return new BatchSyncResponse(req.deviceId(), applied, duplicates, conflicts, results);
    }

    @GetMapping("/history")
    public List<SyncOperationLog> history() {
        return syncRepo.findTop50ByOrganizationIdOrderBySyncedAtDesc(SecurityContextUtil.requireActiveOrganizationId());
    }
}
