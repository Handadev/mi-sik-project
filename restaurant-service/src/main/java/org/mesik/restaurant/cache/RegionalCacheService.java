package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantListResponse;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

/**
 * H3 지역 기반 레스토랑 캐시 서비스.
 * 지역별 레스토랑 검색 결과를 캐싱합니다.
 */
public interface RegionalCacheService {

    /**
     * H3 인덱스와 페이지 기반으로 캐시를 조회하거나, 캐시 미스 시 데이터를 조회하여 캐싱합니다.
     *
     * @param h3Index     H3 인덱스
     * @param page        페이지 번호
     * @param dataFetcher 캐시 미스 시 데이터를 조회하는 함수
     * @return 레스토랑 목록 응답
     */
    Mono<RestaurantListResponse> getCachedOrFetch(
            String h3Index,
            int page,
            Supplier<Mono<RestaurantListResponse>> dataFetcher
    );

    /**
     * 특정 H3 인덱스의 모든 페이지 캐시를 삭제합니다.
     *
     * @param h3Index H3 인덱스
     * @return 삭제된 캐시 키 수
     */
    Mono<Long> evictByH3Index(String h3Index);
}
