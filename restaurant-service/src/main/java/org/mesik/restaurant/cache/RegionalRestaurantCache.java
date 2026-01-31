package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantResponse;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * H3 지역 기반 레스토랑 목록 캐시 DTO.
 * 지역별 레스토랑 검색 결과를 캐싱하는데 사용합니다.
 */
public record RegionalRestaurantCache(
        String h3Index,
        int page,
        List<RestaurantResponse> restaurants,
        long totalElements,
        LocalDateTime cachedAt
) implements Serializable {

    /**
     * 새로운 RegionalRestaurantCache 인스턴스를 생성합니다.
     *
     * @param h3Index       H3 인덱스
     * @param page          페이지 번호
     * @param restaurants   레스토랑 목록
     * @param totalElements 전체 요소 수
     * @return RegionalRestaurantCache 인스턴스
     */
    public static RegionalRestaurantCache of(
            String h3Index,
            int page,
            List<RestaurantResponse> restaurants,
            long totalElements) {
        return new RegionalRestaurantCache(
                h3Index,
                page,
                restaurants,
                totalElements,
                LocalDateTime.now()
        );
    }

    /**
     * 빈 결과를 위한 캐시 인스턴스를 생성합니다.
     *
     * @param h3Index H3 인덱스
     * @param page    페이지 번호
     * @return 빈 RegionalRestaurantCache 인스턴스
     */
    public static RegionalRestaurantCache empty(String h3Index, int page) {
        return new RegionalRestaurantCache(
                h3Index,
                page,
                List.of(),
                0L,
                LocalDateTime.now()
        );
    }
}
