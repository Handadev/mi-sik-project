package org.mesik.restaurant.cache;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * H3 인덱스 기반 마커 캐시.
 * 특정 H3 영역 내 모든 마커 정보를 일괄 캐싱합니다.
 */
public record H3MarkerCache(
        String h3Index,
        int resolution,
        List<MarkerCacheEntry> markers,
        LocalDateTime cachedAt
) implements Serializable {

    /**
     * 새로운 H3MarkerCache 인스턴스를 생성합니다.
     *
     * @param h3Index    H3 인덱스
     * @param resolution H3 해상도 (5-8)
     * @param markers    마커 목록
     * @return H3MarkerCache 인스턴스
     */
    public static H3MarkerCache of(String h3Index, int resolution, List<MarkerCacheEntry> markers) {
        return new H3MarkerCache(
                h3Index,
                resolution,
                markers != null ? markers : List.of(),
                LocalDateTime.now()
        );
    }

    /**
     * 빈 결과를 위한 캐시 인스턴스를 생성합니다.
     *
     * @param h3Index    H3 인덱스
     * @param resolution H3 해상도
     * @return 빈 H3MarkerCache 인스턴스
     */
    public static H3MarkerCache empty(String h3Index, int resolution) {
        return new H3MarkerCache(
                h3Index,
                resolution,
                List.of(),
                LocalDateTime.now()
        );
    }

    /**
     * 캐시에 포함된 마커 수를 반환합니다.
     *
     * @return 마커 수
     */
    public int size() {
        return markers != null ? markers.size() : 0;
    }

    /**
     * 캐시가 비어있는지 확인합니다.
     *
     * @return 비어있으면 true
     */
    public boolean isEmpty() {
        return markers == null || markers.isEmpty();
    }
}
