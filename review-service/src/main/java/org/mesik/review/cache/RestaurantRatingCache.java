package org.mesik.review.cache;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

public record RestaurantRatingCache(
        String restaurantId,
        Double averageRating,
        Long reviewCount,
        Map<Integer, Long> ratingDistribution,
        LocalDateTime cachedAt
) implements Serializable {

    public static RestaurantRatingCache of(
            String restaurantId,
            Double averageRating,
            Long reviewCount,
            Map<Integer, Long> ratingDistribution) {
        return new RestaurantRatingCache(
                restaurantId,
                averageRating,
                reviewCount,
                ratingDistribution,
                LocalDateTime.now()
        );
    }

    public static RestaurantRatingCache empty(String restaurantId) {
        return new RestaurantRatingCache(
                restaurantId,
                0.0,
                0L,
                Map.of(),
                LocalDateTime.now()
        );
    }
}
