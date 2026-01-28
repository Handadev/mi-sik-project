package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserStatusChangeRequest(
        @NotBlank(message = "상태는 필수입니다")
        @Pattern(regexp = "^(ACTIVE|INACTIVE|SUSPENDED)$", message = "상태는 ACTIVE, INACTIVE, SUSPENDED 중 하나여야 합니다")
        String status,

        String reason
) {
}
