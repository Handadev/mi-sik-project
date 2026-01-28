package org.mesik.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReportProcessRequest(
        @NotBlank(message = "액션은 필수입니다")
        @Pattern(regexp = "^(RESOLVE|REJECT)$", message = "액션은 RESOLVE 또는 REJECT여야 합니다")
        String action,

        String resolutionNote
) {
}
