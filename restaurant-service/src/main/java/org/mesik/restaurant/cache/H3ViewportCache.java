package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantResponse;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * H3 인덱스 기반 뷰포트 검색 캐시.
 * 특정 H3 영역 내 모든 레스토랑 정보를 일괄 캐싱합니다.
 */
public record H3ViewportCache(
        String h3Index,
        int resolution,
        List<RestaurantResponse> restaurants,
        LocalDateTime cachedAt
) implements Serializable {

    /**
     * 새로운 H3ViewportCache 인스턴스를 생성합니다.
     *
     * @param h3Index     H3 인덱스
     * @param resolution  H3 해상도 (5-8)
     * @param restaurants 레스토랑 목록
     * @return H3ViewportCache 인스턴스
     */
    public static H3ViewportCache of(String h3Index, int resolution, List<RestaurantResponse> restaurants) {
        return new H3ViewportCache(h3Index, resolution, restaurants != null ? restaurants : List.of(), LocalDateTime.now());
    }

    /**
     * 빈 결과를 위한 캐시 인스턴스를 생성합니다.
     *
     * @param h3Index    H3 인덱스
     * @param resolution H3 해상도
     * @return 빈 H3ViewportCache 인스턴스
     */
    public static H3ViewportCache empty(String h3Index, int resolution) {
        return new H3ViewportCache(h3Index, resolution, List.of(), LocalDateTime.now());
    }

    /**
     * 캐시에 포함된 레스토랑 수를 반환합니다.
     *
     * @return 레스토랑 수
     */
    public int size() {
        return restaurants != null ? restaurants.size() : 0;
    }

    /**
     * 캐시가 비어있는지 확인합니다.
     *
     * @return 비어있으면 true
     */
    public boolean isEmpty() {
        return restaurants == null || restaurants.isEmpty();
    }
}
