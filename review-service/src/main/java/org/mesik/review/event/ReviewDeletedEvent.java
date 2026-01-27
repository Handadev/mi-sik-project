package org.mesik.review.event;

public record ReviewDeletedEvent(
        String restaurantId,
        Long reviewId,
        Integer rating
) implements ReviewEvent {
}
