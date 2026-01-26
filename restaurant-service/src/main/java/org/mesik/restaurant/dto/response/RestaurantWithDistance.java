package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.document.Restaurant;

public record RestaurantWithDistance(
        Restaurant restaurant,
        Double distance
) {
    public static RestaurantWithDistance of(Restaurant restaurant, Double distance) {
        return new RestaurantWithDistance(restaurant, distance);
    }
}
