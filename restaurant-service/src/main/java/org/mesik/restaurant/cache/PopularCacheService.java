package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantResponse;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Supplier;

/**
 * 인기 레스토랑 캐시 서비스.
 * 카테고리별 인기 레스토랑 목록을 캐싱합니다.
 */
public interface PopularCacheService {

    /**
     * 카테고리별 인기 레스토랑 목록을 캐시에서 조회하거나, 캐시 미스 시 데이터를 조회하여 캐싱합니다.
     *
     * @param category    카테고리명 (ALL, 한식, 양식 등)
     * @param limit       조회할 레스토랑 수
     * @param dataFetcher 캐시 미스 시 데이터를 조회하는 함수
     * @return 인기 레스토랑 목록
     */
    Mono<List<RestaurantResponse>> getPopularByCategory(
            String category,
            int limit,
            Supplier<Mono<List<RestaurantResponse>>> dataFetcher
    );

    /**
     * 모든 카테고리의 인기 레스토랑 캐시를 갱신합니다.
     *
     * @param categories   갱신할 카테고리 목록
     * @param dataFetcher  카테고리별 데이터를 조회하는 함수
     * @return 갱신된 카테고리 수
     */
    Mono<Long> refreshAllCategories(
            List<String> categories,
            java.util.function.Function<String, Mono<List<RestaurantResponse>>> dataFetcher
    );

    /**
     * 특정 카테고리의 인기 레스토랑 캐시를 삭제합니다.
     *
     * @param category 카테고리명
     * @return 삭제 여부
     */
    Mono<Boolean> evictByCategory(String category);
}
