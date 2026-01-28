package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReviewStatusChangeRequest(
        @NotBlank(message = "상태는 필수입니다")
        @Pattern(regexp = "^(ACTIVE|HIDDEN|DELETED)$", message = "상태는 ACTIVE, HIDDEN, DELETED 중 하나여야 합니다")
        String status,

        String reason
) {
}
