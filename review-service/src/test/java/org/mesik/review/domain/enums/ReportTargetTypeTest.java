package org.mesik.review.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReportTargetType 테스트")
class ReportTargetTypeTest {

    @Test
    @DisplayName("ReportTargetType은 2개의 값을 가진다")
    void shouldHaveTwoValues() {
        // given & when
        ReportTargetType[] values = ReportTargetType.values();

        // then
        assertThat(values).hasSize(2);
    }

    @Test
    @DisplayName("REVIEW는 리뷰 신고를 나타낸다")
    void reviewShouldRepresentReviewReport() {
        // given
        ReportTargetType type = ReportTargetType.REVIEW;

        // then
        assertThat(type.getDescription()).isEqualTo("리뷰 신고");
    }

    @Test
    @DisplayName("USER는 사용자 신고를 나타낸다")
    void userShouldRepresentUserReport() {
        // given
        ReportTargetType type = ReportTargetType.USER;

        // then
        assertThat(type.getDescription()).isEqualTo("사용자 신고");
    }
}
