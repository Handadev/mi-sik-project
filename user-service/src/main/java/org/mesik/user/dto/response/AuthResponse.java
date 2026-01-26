package org.mesik.user.dto.response;

import org.mesik.user.domain.entity.RefreshToken;

/**
 * 내부용 인증 응답 DTO
 * Access Token과 Refresh Token을 함께 반환
 */
public record AuthResponse(
        String accessToken,
        RefreshToken refreshToken,
        Long expiresIn
) {
    /**
     * TokenResponse로 변환 (외부 API 응답용)
     * Refresh Token은 Cookie로 전달되므로 TokenResponse에는 포함하지 않음
     */
    public TokenResponse toTokenResponse() {
        return new TokenResponse(accessToken, expiresIn);
    }
}
