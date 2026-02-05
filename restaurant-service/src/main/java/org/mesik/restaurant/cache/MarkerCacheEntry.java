package org.mesik.restaurant.cache;

import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;

import java.io.Serializable;
import java.util.List;

/**
 * 지도 마커 표시용 캐시 엔트리.
 * 마커 렌더링에 필요한 최소한의 정보만 포함합니다.
 */
public record MarkerCacheEntry(
        String id,
        String name,
        double lat,
        double lng,
        List<String> foodTypes,
        MainCategory mainCategory
) implements Serializable {

    /**
     * Restaurant 도메인 객체에서 MarkerCacheEntry를 생성합니다.
     *
     * @param restaurant Restaurant 도메인 객체
     * @return MarkerCacheEntry 인스턴스
     * @throws IllegalArgumentException restaurant가 null이거나 coordinates가 없는 경우
     */
    public static MarkerCacheEntry from(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant must not be null");
        }
        if (restaurant.getCoordinates() == null) {
            throw new IllegalArgumentException("Restaurant coordinates must not be null");
        }

        return new MarkerCacheEntry(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getCoordinates().getY(),  // latitude
                restaurant.getCoordinates().getX(),  // longitude
                restaurant.getFoodTypes() != null ? restaurant.getFoodTypes() : List.of(),
                restaurant.getMainCategory()
        );
    }
}
