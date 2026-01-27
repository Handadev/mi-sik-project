package org.mesik.review.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.domain.enums.ReportReason;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Report Entity 테스트")
class ReportTest {

    @Test
    @DisplayName("Report를 생성할 수 있다")
    void shouldCreateReport() {
        // given & when
        Report report = Report.builder()
                .reporterId(1L)
                .targetType(ReportTargetType.REVIEW)
                .targetId(100L)
                .reason(ReportReason.SPAM)
                .description("광고성 리뷰입니다")
                .status(ReportStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        // then
        assertThat(report).isNotNull();
        assertThat(report.getReporterId()).isEqualTo(1L);
        assertThat(report.getTargetType()).isEqualTo(ReportTargetType.REVIEW);
        assertThat(report.getTargetId()).isEqualTo(100L);
        assertThat(report.getReason()).isEqualTo(ReportReason.SPAM);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
    }

    @Test
    @DisplayName("Report의 기본 상태는 PENDING이다")
    void defaultStatusShouldBePending() {
        // given
        Report report = Report.builder()
                .reporterId(1L)
                .targetType(ReportTargetType.REVIEW)
                .targetId(100L)
                .reason(ReportReason.INAPPROPRIATE)
                .status(ReportStatus.PENDING)
                .build();

        // then
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
    }

    @Test
    @DisplayName("Report 처리 완료 시 resolvedAt이 설정된다")
    void shouldSetResolvedAtWhenResolved() {
        // given
        LocalDateTime resolvedAt = LocalDateTime.now();

        Report report = Report.builder()
                .reporterId(1L)
                .targetType(ReportTargetType.REVIEW)
                .targetId(100L)
                .reason(ReportReason.FALSE_INFO)
                .status(ReportStatus.RESOLVED)
                .adminNote("허위 정보로 확인되어 숨김 처리함")
                .resolvedAt(resolvedAt)
                .build();

        // then
        assertThat(report.getStatus()).isEqualTo(ReportStatus.RESOLVED);
        assertThat(report.getResolvedAt()).isEqualTo(resolvedAt);
        assertThat(report.getAdminNote()).isNotNull();
    }
}
