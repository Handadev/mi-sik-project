package org.mesik.review.event;

public record ReviewCreatedEvent(
        String restaurantId,
        Long reviewId,
        Integer rating
) implements ReviewEvent {
}
