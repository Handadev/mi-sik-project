package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record RestaurantListResponse(
        List<RestaurantItem> restaurants,
        PageInfo pageInfo
) {
    public record RestaurantItem(
            String id,
            String name,
            String address,
            String province,
            String phone,
            List<String> foodTypes,
            Instant createdAt,
            Instant updatedAt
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
