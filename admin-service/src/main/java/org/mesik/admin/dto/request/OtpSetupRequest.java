package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OtpSetupRequest(
        @NotBlank(message = "Access Token은 필수입니다")
        String accessToken
) {}
