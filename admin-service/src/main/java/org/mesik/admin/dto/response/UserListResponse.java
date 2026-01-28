package org.mesik.admin.dto.response;

import java.time.Instant;
import java.util.List;

public record UserListResponse(
        List<UserItem> users,
        PageInfo pageInfo
) {
    public record UserItem(
            Long id,
            String email,
            String nickname,
            String profileImageUrl,
            String provider,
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
