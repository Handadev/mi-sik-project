package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantResponse;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 카테고리별 인기 레스토랑 캐시 DTO.
 * 인기 레스토랑 목록을 카테고리별로 캐싱하는데 사용합니다.
 */
public record PopularRestaurantCache(
        String category,
        List<RestaurantResponse> restaurants,
        LocalDateTime cachedAt
) implements Serializable {

    public static final String ALL_CATEGORY = "ALL";

    /**
     * 새로운 PopularRestaurantCache 인스턴스를 생성합니다.
     *
     * @param category    카테고리 (ALL, 한식, 양식 등)
     * @param restaurants 인기 레스토랑 목록
     * @return PopularRestaurantCache 인스턴스
     */
    public static PopularRestaurantCache of(String category, List<RestaurantResponse> restaurants) {
        return new PopularRestaurantCache(category, restaurants, LocalDateTime.now());
    }

    /**
     * 빈 결과를 위한 캐시 인스턴스를 생성합니다.
     *
     * @param category 카테고리
     * @return 빈 PopularRestaurantCache 인스턴스
     */
    public static PopularRestaurantCache empty(String category) {
        return new PopularRestaurantCache(category, List.of(), LocalDateTime.now());
    }
}
