package org.mesik.review.dto.request;

import jakarta.validation.constraints.NotNull;
import org.mesik.review.domain.enums.ReportReason;

public record ReportCreateRequest(
        @NotNull(message = "신고 사유는 필수입니다")
        ReportReason reason,

        String description
) {
}
