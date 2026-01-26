package org.mesik.user.dto.response;

import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;

import java.time.LocalDateTime;

/**
 * 사용자 정보 응답 DTO
 */
public record UserResponse(
        Long id,
        String email,
        String nickname,
        String profileImageUrl,
        AuthProvider provider,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getProfileImageUrl(),
                user.getProvider(),
                user.getCreatedAt()
        );
    }
}
