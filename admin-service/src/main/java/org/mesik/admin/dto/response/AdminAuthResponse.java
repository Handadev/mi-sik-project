package org.mesik.admin.dto.response;

import org.mesik.admin.domain.entity.AdminRefreshToken;

public record AdminAuthResponse(
        String accessToken,
        AdminRefreshToken refreshToken,
        long expiresIn
) {
    public AdminTokenResponse toTokenResponse() {
        return AdminTokenResponse.of(accessToken, expiresIn);
    }
}
