package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record ReviewListResponse(
        List<ReviewItem> reviews,
        PageInfo pageInfo
) {
    public record ReviewItem(
            Long id,
            Long userId,
            String restaurantId,
            Integer rating,
            String contentPreview,
            Integer likeCount,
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
