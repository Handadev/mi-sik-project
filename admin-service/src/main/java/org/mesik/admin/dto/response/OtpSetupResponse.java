package org.mesik.admin.dto.response;

public record OtpSetupResponse(
        String secret,
        String qrCodeBase64
) {
    public static OtpSetupResponse of(String secret, String qrCodeBase64) {
        return new OtpSetupResponse(secret, qrCodeBase64);
    }
}
