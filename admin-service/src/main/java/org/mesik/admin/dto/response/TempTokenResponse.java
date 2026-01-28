package org.mesik.admin.dto.response;

public record TempTokenResponse(
        String status,
        String tempToken,
        long expiresIn
) {
    public static TempTokenResponse of(String tempToken, long expiresIn) {
        return new TempTokenResponse("OTP_REQUIRED", tempToken, expiresIn);
    }
}
