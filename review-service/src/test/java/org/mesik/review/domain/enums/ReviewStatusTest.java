package org.mesik.review.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReviewStatus 테스트")
class ReviewStatusTest {

    @Test
    @DisplayName("ReviewStatus는 3개의 값을 가진다")
    void shouldHaveThreeValues() {
        // given & when
        ReviewStatus[] values = ReviewStatus.values();

        // then
        assertThat(values).hasSize(3);
    }

    @Test
    @DisplayName("ACTIVE는 공개 상태를 나타낸다")
    void activeShouldRepresentPublicStatus() {
        // given
        ReviewStatus status = ReviewStatus.ACTIVE;

        // then
        assertThat(status.getDescription()).isEqualTo("공개");
    }

    @Test
    @DisplayName("HIDDEN은 숨김 상태를 나타낸다")
    void hiddenShouldRepresentHiddenStatus() {
        // given
        ReviewStatus status = ReviewStatus.HIDDEN;

        // then
        assertThat(status.getDescription()).isEqualTo("숨김");
    }

    @Test
    @DisplayName("DELETED는 삭제 상태를 나타낸다")
    void deletedShouldRepresentDeletedStatus() {
        // given
        ReviewStatus status = ReviewStatus.DELETED;

        // then
        assertThat(status.getDescription()).isEqualTo("삭제");
    }
}
