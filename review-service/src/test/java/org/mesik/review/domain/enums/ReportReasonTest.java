package org.mesik.review.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReportReason 테스트")
class ReportReasonTest {

    @Test
    @DisplayName("ReportReason은 4개의 값을 가진다")
    void shouldHaveFourValues() {
        // given & when
        ReportReason[] values = ReportReason.values();

        // then
        assertThat(values).hasSize(4);
    }

    @Test
    @DisplayName("SPAM은 스팸/광고를 나타낸다")
    void spamShouldRepresentSpamReason() {
        // given
        ReportReason reason = ReportReason.SPAM;

        // then
        assertThat(reason.getDescription()).isEqualTo("스팸/광고");
    }

    @Test
    @DisplayName("INAPPROPRIATE는 부적절한 내용을 나타낸다")
    void inappropriateShouldRepresentInappropriateContent() {
        // given
        ReportReason reason = ReportReason.INAPPROPRIATE;

        // then
        assertThat(reason.getDescription()).isEqualTo("부적절한 내용");
    }

    @Test
    @DisplayName("FALSE_INFO는 허위 정보를 나타낸다")
    void falseInfoShouldRepresentFalseInformation() {
        // given
        ReportReason reason = ReportReason.FALSE_INFO;

        // then
        assertThat(reason.getDescription()).isEqualTo("허위 정보");
    }

    @Test
    @DisplayName("OTHER는 기타 사유를 나타낸다")
    void otherShouldRepresentOtherReason() {
        // given
        ReportReason reason = ReportReason.OTHER;

        // then
        assertThat(reason.getDescription()).isEqualTo("기타");
    }
}
