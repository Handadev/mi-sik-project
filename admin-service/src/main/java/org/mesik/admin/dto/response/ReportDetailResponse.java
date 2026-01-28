package org.mesik.admin.dto.response;

import java.time.Instant;

public record ReportDetailResponse(
        Long id,
        Long reporterId,
        String targetType,
        String targetId,
        String reason,
        String description,
        String status,
        Long processedBy,
        Instant processedAt,
        String resolutionNote,
        Instant createdAt,
        Instant updatedAt
) {
}
