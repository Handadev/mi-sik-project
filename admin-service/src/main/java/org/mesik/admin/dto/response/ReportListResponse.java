package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record ReportListResponse(
        List<ReportItem> reports,
        PageInfo pageInfo
) {
    public record ReportItem(
            Long id,
            Long reporterId,
            String targetType,
            String targetId,
            String reason,
            String status,
            Instant createdAt
    ) {
    }

    public record PageInfo(
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext,
            boolean hasPrevious
    ) {
    }
}
