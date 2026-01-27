package org.mesik.review.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public void publishCreated(String restaurantId, Long reviewId, Integer rating) {
        ReviewCreatedEvent event = new ReviewCreatedEvent(restaurantId, reviewId, rating);
        log.debug("리뷰 생성 이벤트 발행: restaurantId={}, reviewId={}, rating={}",
                restaurantId, reviewId, rating);
        eventPublisher.publishEvent(event);
    }

    public void publishUpdated(String restaurantId, Long reviewId, Integer oldRating, Integer newRating) {
        ReviewUpdatedEvent event = new ReviewUpdatedEvent(restaurantId, reviewId, oldRating, newRating);
        log.debug("리뷰 수정 이벤트 발행: restaurantId={}, reviewId={}, oldRating={}, newRating={}",
                restaurantId, reviewId, oldRating, newRating);
        eventPublisher.publishEvent(event);
    }

    public void publishDeleted(String restaurantId, Long reviewId, Integer rating) {
        ReviewDeletedEvent event = new ReviewDeletedEvent(restaurantId, reviewId, rating);
        log.debug("리뷰 삭제 이벤트 발행: restaurantId={}, reviewId={}, rating={}",
                restaurantId, reviewId, rating);
        eventPublisher.publishEvent(event);
    }
}
