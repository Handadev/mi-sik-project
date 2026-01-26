package org.mesik.user.dto.oauth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Google OAuth Token 응답 DTO
 * Authorization Code를 Access Token으로 교환할 때 반환되는 응답
 */
public record GoogleTokenResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("refresh_token")
        String refreshToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        Integer expiresIn,

        String scope,

        @JsonProperty("id_token")
        String idToken
) {
}
