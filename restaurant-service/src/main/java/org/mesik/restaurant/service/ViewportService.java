package org.mesik.restaurant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.cache.H3ViewportCache;
import org.mesik.restaurant.cache.MarkerCacheServiceImpl;
import org.mesik.restaurant.cache.ViewportCacheService;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.dto.request.ViewportSearchRequest;
import org.mesik.restaurant.dto.response.PageInfo;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.dto.response.ScoreDto;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.mesik.restaurant.util.H3Util;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 뷰포트(지도 영역) 기반 레스토랑 검색 서비스.
 * H3 공간 인덱싱과 Redis 캐시를 활용하여 지도 뷰포트 내 레스토랑을 조회합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ViewportService {

    private final ViewportCacheService viewportCacheService;
    private final RestaurantRepository restaurantRepository;
    private final H3Util h3Util;

    /**
     * 뷰포트 영역 내 레스토랑을 조회합니다.
     *
     * @param request 뷰포트 검색 요청 (SW/NE 좌표, 줌 레벨, 필터, 정렬, 페이징)
     * @return 레스토랑 목록 응답
     */
    public Mono<RestaurantListResponse> getViewportRestaurants(ViewportSearchRequest request) {
        int zoom = request.zoom();
        int resolution = MarkerCacheServiceImpl.zoomToResolution(zoom);

        List<String> h3Cells = h3Util.viewportToCells(
                request.swLat(), request.swLng(),
                request.neLat(), request.neLng(),
                resolution);

        if (h3Cells.isEmpty()) {
            log.warn("No H3 cells for viewport sw({},{}), ne({},{})",
                    request.swLat(), request.swLng(), request.neLat(), request.neLng());
            return Mono.just(RestaurantListResponse.of(List.of(), PageInfo.of(0, request.size(), 0)));
        }

        log.debug("Viewport covers {} H3 cells at resolution {}", h3Cells.size(), resolution);

        return viewportCacheService.getForMultipleH3(
                h3Cells,
                resolution,
                h3Index -> findRestaurantsByH3(h3Index, resolution)
        )
        .collectList()
        .map(caches -> mergeAndPaginate(caches, request));
    }

    /**
     * H3 인덱스로 레스토랑을 조회합니다.
     */
    private Mono<List<org.mesik.restaurant.domain.document.Restaurant>> findRestaurantsByH3(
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

    /**
     * 여러 H3 셀의 캐시 결과를 병합하고, 필터/정렬/페이지네이션을 적용합니다.
     */
    private RestaurantListResponse mergeAndPaginate(List<H3ViewportCache> caches, ViewportSearchRequest request) {
        // 1. 모든 캐시에서 레스토랑 추출 + 중복 제거
        List<RestaurantResponse> allRestaurants = caches.stream()
                .flatMap(cache -> cache.restaurants().stream())
                .collect(Collectors.toMap(
                        RestaurantResponse::id,
                        r -> r,
                        (existing, replacement) -> existing
                ))
                .values()
                .stream()
                .toList();

        // 2. 필터 적용
        List<RestaurantResponse> filtered = allRestaurants.stream()
                .filter(r -> filterByMainCategory(r, request.mainCategory()))
                .filter(r -> filterByMinRating(r, request.minRating()))
                .toList();

        // 3. 정렬
        List<RestaurantResponse> sorted = sortRestaurants(filtered, request.sort());

        // 4. 페이지네이션
        long totalElements = sorted.size();
        int fromIndex = Math.min(request.page() * request.size(), sorted.size());
        int toIndex = Math.min(fromIndex + request.size(), sorted.size());
        List<RestaurantResponse> pagedContent = sorted.subList(fromIndex, toIndex);

        PageInfo pageInfo = PageInfo.of(request.page(), request.size(), totalElements);
        return RestaurantListResponse.of(pagedContent, pageInfo);
    }

    private boolean filterByMainCategory(RestaurantResponse r, String mainCategory) {
        if (mainCategory == null || mainCategory.isBlank()) return true;
        MainCategory category = MainCategory.fromCode(mainCategory);
        return category.equals(r.mainCategory());
    }

    private boolean filterByMinRating(RestaurantResponse r, Double minRating) {
        if (minRating == null) return true;
        if (r.score() == null || r.score().sikSin() == null) return false;
        return r.score().sikSin().userScore() >= minRating;
    }

    private List<RestaurantResponse> sortRestaurants(List<RestaurantResponse> restaurants, String sort) {
        if ("rating".equals(sort)) {
            return restaurants.stream()
                    .sorted(Comparator.comparingDouble((RestaurantResponse r) -> {
                        if (r.score() == null || r.score().sikSin() == null) return 0.0;
                        return r.score().sikSin().userScore();
                    }).reversed())
                    .toList();
        }
        // default: keep original order
        return restaurants;
    }
}
