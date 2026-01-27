package org.mesik.review.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReportStatus 테스트")
class ReportStatusTest {

    @Test
    @DisplayName("ReportStatus는 3개의 값을 가진다")
    void shouldHaveThreeValues() {
        // given & when
        ReportStatus[] values = ReportStatus.values();

        // then
        assertThat(values).hasSize(3);
    }

    @Test
    @DisplayName("PENDING은 대기 중 상태를 나타낸다")
    void pendingShouldRepresentPendingStatus() {
        // given
        ReportStatus status = ReportStatus.PENDING;

        // then
        assertThat(status.getDescription()).isEqualTo("대기 중");
    }

    @Test
    @DisplayName("RESOLVED는 처리 완료 상태를 나타낸다")
    void resolvedShouldRepresentResolvedStatus() {
        // given
        ReportStatus status = ReportStatus.RESOLVED;

        // then
        assertThat(status.getDescription()).isEqualTo("처리 완료");
    }

    @Test
    @DisplayName("DISMISSED는 기각 상태를 나타낸다")
    void dismissedShouldRepresentDismissedStatus() {
        // given
        ReportStatus status = ReportStatus.DISMISSED;

        // then
        assertThat(status.getDescription()).isEqualTo("기각");
    }
}
