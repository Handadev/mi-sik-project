package org.mesik.review.event;

public sealed interface ReviewEvent
        permits ReviewCreatedEvent, ReviewUpdatedEvent, ReviewDeletedEvent {

    String restaurantId();

    Long reviewId();
}
