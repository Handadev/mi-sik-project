package org.mesik.review.event;

public record ReviewUpdatedEvent(
        String restaurantId,
        Long reviewId,
        Integer oldRating,
        Integer newRating
) implements ReviewEvent {

    public boolean isRatingChanged() {
        return !oldRating.equals(newRating);
    }
}
