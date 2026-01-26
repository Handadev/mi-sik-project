package org.mesik.restaurant.dto.response;

import java.util.List;

public record RestaurantListResponse(
        List<RestaurantResponse> content,
        PageInfo page
) {

    public static RestaurantListResponse of(List<RestaurantResponse> content, PageInfo page) {
        return new RestaurantListResponse(content, page);
    }
}
