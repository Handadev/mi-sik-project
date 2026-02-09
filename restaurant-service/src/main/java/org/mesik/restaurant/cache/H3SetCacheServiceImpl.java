package org.mesik.restaurant.cache;

import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * H3 SET 인덱스 + Restaurant Hash 기반 캐시 서비스 구현체.
 * crawling-service가 Valkey에 적재한 데이터를 SUNION + HGETALL로 조회합니다.
 */
@Slf4j
@Service
public class H3SetCacheServiceImpl implements H3SetCacheService {

    private static final String H3_KEY_PREFIX = "restaurant:h3:";
    private static final String DETAIL_KEY_PREFIX = "restaurant:detail:";

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public H3SetCacheServiceImpl(
            @Qualifier("reactiveRedisTemplate") ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<List<RestaurantResponse>> getRestaurantsByViewport(List<String> h3Cells, int resolution) {
        if (h3Cells == null || h3Cells.isEmpty()) {
            return Mono.just(List.of());
        }

        // Step 1: H3 SET에서 restaurant ID 합집합 조회
        Flux<String> restaurantIds = getRestaurantIds(h3Cells, resolution);

        // Step 2: 각 ID의 Detail Hash 조회 → RestaurantResponse 변환
        return restaurantIds
                .flatMap(this::fetchDetailHash)
                .collectList()
                .doOnNext(list -> log.debug("Fetched {} restaurants from {} H3 cells at resolution {}",
                        list.size(), h3Cells.size(), resolution));
    }

    /**
     * H3 SET에서 restaurant ID를 조회합니다.
     * 셀이 1개이면 SMEMBERS, 2개 이상이면 SUNION을 사용합니다.
     */
    private Flux<String> getRestaurantIds(List<String> h3Cells, int resolution) {
        if (h3Cells.size() == 1) {
            String key = buildH3Key(resolution, h3Cells.get(0));
            return redisTemplate.opsForSet().members(key);
        }

        // SUNION: 첫 번째 키와 나머지 키들의 합집합
        String firstKey = buildH3Key(resolution, h3Cells.get(0));
        String secondKey = buildH3Key(resolution, h3Cells.get(1));

        if (h3Cells.size() == 2) {
            return redisTemplate.opsForSet().union(firstKey, secondKey);
        }

        // 3개 이상: union(key, collection)
        List<String> otherKeys = h3Cells.subList(1, h3Cells.size()).stream()
                .map(cell -> buildH3Key(resolution, cell))
                .toList();
        return redisTemplate.opsForSet().union(firstKey, otherKeys);
    }

    /**
     * restaurant:detail:{id} Hash에서 상세 정보를 조회하여 RestaurantResponse로 변환합니다.
     */
    private Mono<RestaurantResponse> fetchDetailHash(String restaurantId) {
        String detailKey = DETAIL_KEY_PREFIX + restaurantId;

        return redisTemplate.<String, String>opsForHash()
                .entries(detailKey)
                .collectMap(Map.Entry::getKey, Map.Entry::getValue)
                .filter(map -> !map.isEmpty())
                .map(RestaurantResponse::fromDetailMap)
                .doOnNext(r -> log.trace("Fetched detail for restaurant: {}", restaurantId));
    }

    private String buildH3Key(int resolution, String h3Index) {
        return H3_KEY_PREFIX + resolution + ":" + h3Index;
    }
}
