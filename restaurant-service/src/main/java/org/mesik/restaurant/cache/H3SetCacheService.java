package org.mesik.restaurant.cache;

import org.mesik.restaurant.dto.response.RestaurantResponse;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * H3 SET 인덱스 + Restaurant Hash 기반 캐시 서비스.
 * crawling-service가 Valkey에 적재한 데이터를 조회합니다.
 *
 * <p>키 구조:
 * <ul>
 *   <li>{@code restaurant:h3:{resolution}:{h3Index}} — SET of restaurant IDs</li>
 *   <li>{@code restaurant:detail:{id}} — HASH with restaurant fields</li>
 * </ul>
 */
public interface H3SetCacheService {

    /**
     * 여러 H3 셀의 레스토랑을 조회합니다.
     * SUNION으로 H3 SET들의 합집합을 구하고,
     * Pipeline HGETALL로 레스토랑 상세 정보를 일괄 조회합니다.
     *
     * @param h3Cells    H3 셀 인덱스 목록
     * @param resolution H3 해상도 (5-8)
     * @return 레스토랑 응답 목록
     */
    Mono<List<RestaurantResponse>> getRestaurantsByViewport(List<String> h3Cells, int resolution);
}
