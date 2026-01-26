package org.mesik.user.dto.response;

/**
 * OAuth Authorization URL 응답 DTO
 */
public record OAuthUrlResponse(
        /**
         * Google OAuth Authorization URL
         */
        String authorizationUrl
) {
}
