package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RestaurantStatusChangeRequest(
        @NotBlank(message = "상태는 필수입니다")
        @Pattern(regexp = "^(ACTIVE|INACTIVE|PENDING)$", message = "상태는 ACTIVE, INACTIVE, PENDING 중 하나여야 합니다")
        String status,

        String reason
) {
}
