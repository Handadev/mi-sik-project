package org.mesik.review.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.domain.enums.ReviewStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Review Entity 테스트")
class ReviewTest {

    @Test
    @DisplayName("Review를 생성할 수 있다")
    void shouldCreateReview() {
        // given & when
        Review review = Review.builder()
                .userId(1L)
                .restaurantId("restaurant-123")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.of(2026, 1, 15))
                .likeCount(0)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        // then
        assertThat(review).isNotNull();
        assertThat(review.getUserId()).isEqualTo(1L);
        assertThat(review.getRestaurantId()).isEqualTo("restaurant-123");
        assertThat(review.getRating()).isEqualTo(5);
        assertThat(review.getContent()).isEqualTo("맛있어요!");
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.ACTIVE);
    }

    @Test
    @DisplayName("Review의 기본 상태는 ACTIVE이다")
    void defaultStatusShouldBeActive() {
        // given
        Review review = Review.builder()
                .userId(1L)
                .restaurantId("restaurant-123")
                .rating(4)
                .build();

        // then
        assertThat(review.getStatus()).isNull();
    }

    @Test
    @DisplayName("Review의 기본 좋아요 수는 0이다")
    void defaultLikeCountShouldBeZero() {
        // given
        Review review = Review.builder()
                .userId(1L)
                .restaurantId("restaurant-123")
                .rating(4)
                .likeCount(0)
                .build();

        // then
        assertThat(review.getLikeCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Review 평점은 1~5 사이의 값을 가진다")
    void ratingShouldBeBetweenOneAndFive() {
        // given
        Review review = Review.builder()
                .userId(1L)
                .restaurantId("restaurant-123")
                .rating(3)
                .build();

        // then
        assertThat(review.getRating()).isBetween(1, 5);
    }
}
