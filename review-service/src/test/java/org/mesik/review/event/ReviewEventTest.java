package org.mesik.review.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReviewEvent 테스트")
class ReviewEventTest {

    @Test
    @DisplayName("ReviewCreatedEvent는 올바른 값을 가진다")
    void shouldCreateReviewCreatedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer rating = 5;

        // when
        ReviewCreatedEvent event = new ReviewCreatedEvent(restaurantId, reviewId, rating);

        // then
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.reviewId()).isEqualTo(reviewId);
        assertThat(event.rating()).isEqualTo(rating);
        assertThat(event).isInstanceOf(ReviewEvent.class);
    }

    @Test
    @DisplayName("ReviewUpdatedEvent는 이전/새 평점을 가진다")
    void shouldCreateReviewUpdatedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer oldRating = 3;
        Integer newRating = 5;

        // when
        ReviewUpdatedEvent event = new ReviewUpdatedEvent(restaurantId, reviewId, oldRating, newRating);

        // then
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.reviewId()).isEqualTo(reviewId);
        assertThat(event.oldRating()).isEqualTo(oldRating);
        assertThat(event.newRating()).isEqualTo(newRating);
        assertThat(event).isInstanceOf(ReviewEvent.class);
    }

    @Test
    @DisplayName("ReviewDeletedEvent는 올바른 값을 가진다")
    void shouldCreateReviewDeletedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer rating = 4;

        // when
        ReviewDeletedEvent event = new ReviewDeletedEvent(restaurantId, reviewId, rating);

        // then
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.reviewId()).isEqualTo(reviewId);
        assertThat(event.rating()).isEqualTo(rating);
        assertThat(event).isInstanceOf(ReviewEvent.class);
    }

    @Test
    @DisplayName("ReviewUpdatedEvent에서 평점이 변경되었는지 확인할 수 있다")
    void shouldDetectRatingChange() {
        // given
        ReviewUpdatedEvent changedEvent = new ReviewUpdatedEvent("r1", 1L, 3, 5);
        ReviewUpdatedEvent unchangedEvent = new ReviewUpdatedEvent("r1", 1L, 4, 4);

        // then
        assertThat(changedEvent.isRatingChanged()).isTrue();
        assertThat(unchangedEvent.isRatingChanged()).isFalse();
    }
}
