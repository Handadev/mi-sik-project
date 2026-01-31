package org.mesik.restaurant.dto.response;

import java.util.List;

/**
 * 레스토랑 목록과 총 개수를 함께 반환하는 DTO.
 * MongoDB $facet 쿼리 결과를 담습니다.
 */
public record RestaurantListWithCount(
        List<RestaurantWithDistance> restaurants,
        long totalCount
) {

    public static RestaurantListWithCount of(List<RestaurantWithDistance> restaurants, long totalCount) {
        return new RestaurantListWithCount(restaurants, totalCount);
    }

    public static RestaurantListWithCount empty() {
        return new RestaurantListWithCount(List.of(), 0L);
    }
}
