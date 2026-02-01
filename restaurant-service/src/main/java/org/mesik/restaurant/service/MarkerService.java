package org.mesik.restaurant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.cache.H3MarkerCache;
import org.mesik.restaurant.cache.MarkerCacheService;
import org.mesik.restaurant.cache.MarkerCacheServiceImpl;
import org.mesik.restaurant.dto.request.MarkerSearchRequest;
import org.mesik.restaurant.dto.response.MarkerListResponse;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.mesik.restaurant.util.H3Util;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 지도 마커 조회 서비스.
 * H3 인덱스 기반으로 마커 데이터를 캐싱하고 조회합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarkerService {

    private final MarkerCacheService markerCacheService;
    private final RestaurantRepository restaurantRepository;
    private final H3Util h3Util;

    /**
     * 지정된 위치와 줌 레벨에 해당하는 마커를 조회합니다.
     *
     * @param request 마커 검색 요청
     * @return 마커 목록 응답
     */
    public Mono<MarkerListResponse> getMarkers(MarkerSearchRequest request) {
        int zoom = request.getZoomOrDefault();
        int resolution = MarkerCacheServiceImpl.zoomToResolution(zoom);

        String centerH3 = h3Util.latLngToCell(request.lat(), request.lng(), resolution);

        if (centerH3 == null) {
            log.warn("Failed to calculate H3 index for lat={}, lng={}", request.lat(), request.lng());
            return Mono.just(new MarkerListResponse(List.of(), resolution, 0));
        }

        // 중심 셀 + 인접 셀 조회 (k-ring 1)
        List<String> h3Indexes = h3Util.gridDisk(centerH3, 1);

        return markerCacheService.getMarkersForMultipleH3(
                h3Indexes,
                resolution,
                h3Index -> findRestaurantsByH3(h3Index, resolution)
        )
        .collectList()
        .map(caches -> MarkerListResponse.from(caches, resolution))
        .doOnSuccess(response -> log.debug("Returned {} markers for zoom={}, resolution={}",
                response.totalCount(), zoom, resolution));
    }

    /**
     * H3 인덱스로 레스토랑을 조회합니다.
     */
    private Mono<java.util.List<org.mesik.restaurant.domain.document.Restaurant>> findRestaurantsByH3(
            String h3Index, int resolution) {

        return switch (resolution) {
            case 5 -> restaurantRepository.findByH3IndexResFive(h3Index).collectList();
            case 6 -> restaurantRepository.findByH3IndexResSix(h3Index).collectList();
            case 7 -> restaurantRepository.findByH3IndexResSeven(h3Index).collectList();
            case 8 -> restaurantRepository.findByH3IndexResEight(h3Index).collectList();
            default -> {
                log.warn("Unsupported H3 resolution: {}", resolution);
                yield Mono.just(List.of());
            }
        };
    }
}
