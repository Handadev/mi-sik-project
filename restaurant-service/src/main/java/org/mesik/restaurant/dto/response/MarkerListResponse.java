package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.cache.H3MarkerCache;
import org.mesik.restaurant.cache.MarkerCacheEntry;

import java.util.List;

/**
 * 지도 마커 목록 응답 DTO.
 */
public record MarkerListResponse(
        List<MarkerDto> markers,
        int resolution,
        int totalCount
) {
    /**
     * H3MarkerCache 목록에서 MarkerListResponse를 생성합니다.
     *
     * @param caches     H3 마커 캐시 목록
     * @param resolution H3 해상도
     * @return MarkerListResponse 인스턴스
     */
    public static MarkerListResponse from(List<H3MarkerCache> caches, int resolution) {
        List<MarkerDto> markers = caches.stream()
                .flatMap(cache -> cache.markers().stream())
                .map(MarkerDto::from)
                .toList();

        return new MarkerListResponse(markers, resolution, markers.size());
    }

    /**
     * 단일 H3MarkerCache에서 MarkerListResponse를 생성합니다.
     *
     * @param cache H3 마커 캐시
     * @return MarkerListResponse 인스턴스
     */
    public static MarkerListResponse from(H3MarkerCache cache) {
        List<MarkerDto> markers = cache.markers().stream()
                .map(MarkerDto::from)
                .toList();

        return new MarkerListResponse(markers, cache.resolution(), markers.size());
    }

    /**
     * 마커 DTO.
     */
    public record MarkerDto(
            String id,
            String name,
            double lat,
            double lng,
            List<String> foodTypes,
            String mainCategory
    ) {
        public static MarkerDto from(MarkerCacheEntry entry) {
            return new MarkerDto(
                    entry.id(),
                    entry.name(),
                    entry.lat(),
                    entry.lng(),
                    entry.foodTypes(),
                    entry.mainCategory() != null ? entry.mainCategory().name() : null
            );
        }
    }
}
