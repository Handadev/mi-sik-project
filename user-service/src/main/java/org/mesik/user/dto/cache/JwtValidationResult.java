package org.mesik.user.dto.cache;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JWT 검증 결과 캐시용 DTO.
 * 검증된 JWT의 claims 정보를 캐싱합니다.
 */
public record JwtValidationResult(
        @JsonProperty("userId") Long userId,
        @JsonProperty("email") String email,
        @JsonProperty("role") String role,
        @JsonProperty("expiresAt") long expiresAt
) {
    @JsonCreator
    public JwtValidationResult {
    }

    /**
     * 토큰이 만료되었는지 확인합니다.
     *
     * @return 만료 여부
     */
    @JsonIgnore
    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
