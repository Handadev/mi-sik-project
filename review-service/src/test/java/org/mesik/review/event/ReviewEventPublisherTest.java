package org.mesik.review.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewEventPublisher 테스트")
class ReviewEventPublisherTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ReviewEventPublisher reviewEventPublisher;

    @Test
    @DisplayName("리뷰 생성 이벤트를 발행한다")
    void shouldPublishReviewCreatedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer rating = 5;

        // when
        reviewEventPublisher.publishCreated(restaurantId, reviewId, rating);

        // then
        ArgumentCaptor<ReviewCreatedEvent> captor = ArgumentCaptor.forClass(ReviewCreatedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());

        ReviewCreatedEvent event = captor.getValue();
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.reviewId()).isEqualTo(reviewId);
        assertThat(event.rating()).isEqualTo(rating);
    }

    @Test
    @DisplayName("리뷰 수정 이벤트를 발행한다")
    void shouldPublishReviewUpdatedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer oldRating = 3;
        Integer newRating = 5;

        // when
        reviewEventPublisher.publishUpdated(restaurantId, reviewId, oldRating, newRating);

        // then
        ArgumentCaptor<ReviewUpdatedEvent> captor = ArgumentCaptor.forClass(ReviewUpdatedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());

        ReviewUpdatedEvent event = captor.getValue();
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.oldRating()).isEqualTo(oldRating);
        assertThat(event.newRating()).isEqualTo(newRating);
    }

    @Test
    @DisplayName("리뷰 삭제 이벤트를 발행한다")
    void shouldPublishReviewDeletedEvent() {
        // given
        String restaurantId = "restaurant-1";
        Long reviewId = 100L;
        Integer rating = 4;

        // when
        reviewEventPublisher.publishDeleted(restaurantId, reviewId, rating);

        // then
        ArgumentCaptor<ReviewDeletedEvent> captor = ArgumentCaptor.forClass(ReviewDeletedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());

        ReviewDeletedEvent event = captor.getValue();
        assertThat(event.restaurantId()).isEqualTo(restaurantId);
        assertThat(event.rating()).isEqualTo(rating);
    }
}
