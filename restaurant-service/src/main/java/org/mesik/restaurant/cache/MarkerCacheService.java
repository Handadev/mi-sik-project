package org.mesik.restaurant.cache;

import org.mesik.restaurant.domain.document.Restaurant;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * H3 인덱스 기반 마커 캐시 서비스.
 * 지도 마커 표시에 필요한 최소한의 레스토랑 정보를 H3 영역별로 캐싱합니다.
 */
public interface MarkerCacheService {

    /**
     * H3 인덱스와 해상도 기반으로 마커 캐시를 조회하거나, 캐시 미스 시 데이터를 조회하여 캐싱합니다.
     *
     * @param h3Index     H3 인덱스
     * @param resolution  H3 해상도 (5-8)
     * @param dataFetcher 캐시 미스 시 데이터를 조회하는 함수
     * @return 마커 캐시
     */
    Mono<H3MarkerCache> getCachedOrFetch(
            String h3Index,
            int resolution,
            Supplier<Mono<List<Restaurant>>> dataFetcher
    );

    /**
     * 여러 H3 인덱스의 마커 캐시를 병렬로 조회합니다.
     *
     * @param h3Indexes   H3 인덱스 목록
     * @param resolution  H3 해상도
     * @param dataFetcher 캐시 미스 시 해당 H3 인덱스의 데이터를 조회하는 함수
     * @return 마커 캐시 Flux
     */
    Flux<H3MarkerCache> getMarkersForMultipleH3(
            List<String> h3Indexes,
            int resolution,
            Function<String, Mono<List<Restaurant>>> dataFetcher
    );

    /**
     * 특정 H3 인덱스의 모든 해상도 마커 캐시를 삭제합니다.
     *
     * @param h3Index H3 인덱스
     * @return 삭제된 캐시 키 수
     */
    Mono<Long> evictByH3Index(String h3Index);
}
