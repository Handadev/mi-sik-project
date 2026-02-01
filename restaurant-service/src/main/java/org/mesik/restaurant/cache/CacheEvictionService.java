package org.mesik.restaurant.cache;

import reactor.core.publisher.Mono;

/**
 * 캐시 무효화 서비스.
 * 레스토랑 변경 시 관련 H3 영역의 캐시를 일괄 무효화합니다.
 */
public interface CacheEvictionService {

    /**
     * 특정 레스토랑과 관련된 모든 캐시를 무효화합니다.
     * 레스토랑의 H3 인덱스 기반으로 Regional 캐시와 Marker 캐시 모두 삭제합니다.
     *
     * @param restaurantId 레스토랑 ID
     * @return 삭제된 캐시 키 수
     */
    Mono<Long> evictCachesForRestaurant(String restaurantId);

    /**
     * 특정 H3 인덱스의 모든 캐시를 무효화합니다.
     *
     * @param h3Index H3 인덱스
     * @return 삭제된 캐시 키 수
     */
    Mono<Long> evictCachesForH3Index(String h3Index);
}
