package org.mesik.review.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReviewLike Entity 테스트")
class ReviewLikeTest {

    @Test
    @DisplayName("ReviewLike를 생성할 수 있다")
    void shouldCreateReviewLike() {
        // given & when
        ReviewLike reviewLike = ReviewLike.builder()
                .userId(1L)
                .reviewId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        // then
        assertThat(reviewLike).isNotNull();
        assertThat(reviewLike.getUserId()).isEqualTo(1L);
        assertThat(reviewLike.getReviewId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("ReviewLike는 사용자 ID와 리뷰 ID로 구성된다")
    void shouldHaveUserIdAndReviewId() {
        // given
        Long userId = 5L;
        Long reviewId = 50L;

        // when
        ReviewLike reviewLike = ReviewLike.builder()
                .userId(userId)
                .reviewId(reviewId)
                .build();

        // then
        assertThat(reviewLike.getUserId()).isEqualTo(userId);
        assertThat(reviewLike.getReviewId()).isEqualTo(reviewId);
    }
}
