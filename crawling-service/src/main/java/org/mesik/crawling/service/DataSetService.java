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
            int insertCount,
            int mergeCount,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        /**
         * 하위 호환성을 위한 생성자 (insertCount, mergeCount 없이)
         */
        public SyncSummary(CpType cpType, int totalCount, int successCount, int failureCount,
                          LocalDateTime startTime, LocalDateTime endTime) {
            this(cpType, totalCount, successCount, failureCount, successCount, 0, startTime, endTime);
        }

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
