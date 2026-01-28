package org.mesik.admin.dto.response;

public record AdminTokenResponse(
        String accessToken,
        long expiresIn
) {
    public static AdminTokenResponse of(String accessToken, long expiresIn) {
        return new AdminTokenResponse(accessToken, expiresIn);
    }
}
