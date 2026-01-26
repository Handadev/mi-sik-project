package org.mesik.user.dto.response;

/**
 * JWT 토큰 응답 DTO
 */
public record TokenResponse(
        String accessToken,
        String tokenType,
        Long expiresIn
) {
    public TokenResponse(String accessToken, Long expiresIn) {
        this(accessToken, "Bearer", expiresIn);
    }
}
