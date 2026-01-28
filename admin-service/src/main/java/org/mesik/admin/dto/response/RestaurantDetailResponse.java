package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record RestaurantDetailResponse(
        String id,
        String name,
        String address,
        String province,
        String phone,
        List<String> foodTypes,
        Double longitude,
        Double latitude,
        Instant createdAt,
        Instant updatedAt,
        // 통계 정보
        Long reviewCount,
        Double averageRating,
        Long favoriteCount
) {
}
