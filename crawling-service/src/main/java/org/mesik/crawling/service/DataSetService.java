package org.mesik.crawling.service;

import org.mesik.crawling.domain.CpType;

import java.time.LocalDateTime;
import java.util.Map;

public interface DataSetService {

    SyncSummary syncByCpType(CpType cpType);

    Map<CpType, SyncSummary> syncAll();

    SyncSummary syncPendingOnly(CpType cpType);

    SyncStatus getSyncStatus(CpType cpType);

    record SyncSummary(
            CpType cpType,
            int totalCount,
            int successCount,
            int failureCount,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        public long durationSeconds() {
            return java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }

    record SyncStatus(
            CpType cpType,
            long pendingCount,
            long processedCount,
            long failedCount
    ) {
        public long totalCount() {
            return pendingCount + processedCount + failedCount;
        }
    }
}
