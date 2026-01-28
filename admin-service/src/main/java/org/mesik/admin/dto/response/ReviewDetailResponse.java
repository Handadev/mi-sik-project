package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record ReviewDetailResponse(
        Long id,
        Long userId,
        String userNickname,
        String restaurantId,
        String restaurantName,
        Integer rating,
        String content,
        List<String> imageUrls,
        Integer likeCount,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
}
