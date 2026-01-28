package org.mesik.admin.dto.response;

import java.time.Instant;

public record UserDetailResponse(
        Long id,
        String email,
        String nickname,
        String profileImageUrl,
        String provider,
        String status,
        Instant createdAt,
        // 추가 정보
        Long reviewCount,
        Instant lastActivityAt
) {
}
