package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OtpLoginRequest(
        @NotBlank(message = "임시 토큰은 필수입니다")
        String tempToken,

        @NotBlank(message = "OTP 코드는 필수입니다")
        @Size(min = 6, max = 6, message = "OTP 코드는 6자리여야 합니다")
        String otpCode
) {}
