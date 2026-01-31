package org.mesik.restaurant.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.dto.response.PageInfo;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

/**
 * H3 지역 기반 레스토랑 캐시 서비스 구현체.
 * ReactiveRedisTemplate을 사용하여 지역별 레스토랑 검색 결과를 캐싱합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegionalCacheServiceImpl implements RegionalCacheService {

    private final ReactiveRedisTemplate<String, RegionalRestaurantCache> redisTemplate;
    private final CacheProperties cacheProperties;

    @Override
    public Mono<RestaurantListResponse> getCachedOrFetch(
            String h3Index,
            int page,
            Supplier<Mono<RestaurantListResponse>> dataFetcher) {

        String cacheKey = RestaurantCacheKeys.h3RegionWithPage(h3Index, page);

        return redisTemplate.opsForValue().get(cacheKey)
                .map(this::toResponse)
                .switchIfEmpty(
                        dataFetcher.get()
                                .flatMap(response -> cacheAndReturn(cacheKey, h3Index, page, response))
                )
                .doOnNext(response -> log.debug("Regional cache response for h3={}, page={}: {} items",
                        h3Index, page, response.content().size()));
    }

    @Override
    public Mono<Long> evictByH3Index(String h3Index) {
        String pattern = RestaurantCacheKeys.h3RegionPattern(h3Index);

        return redisTemplate.keys(pattern)
                .flatMap(key -> redisTemplate.delete(key))
                .reduce(0L, Long::sum)
                .doOnNext(count -> log.info("Evicted {} regional cache entries for h3={}", count, h3Index));
    }

    private Mono<RestaurantListResponse> cacheAndReturn(
            String cacheKey,
            String h3Index,
            int page,
            RestaurantListResponse response) {

        RegionalRestaurantCache cache = RegionalRestaurantCache.of(
                h3Index,
                page,
                response.content(),
                response.page().totalElements()
        );

        return redisTemplate.opsForValue()
                .set(cacheKey, cache, cacheProperties.getTtl().getHot())
                .thenReturn(response)
                .doOnSuccess(r -> log.debug("Cached regional data for h3={}, page={}", h3Index, page));
    }

    private RestaurantListResponse toResponse(RegionalRestaurantCache cache) {
        int size = cache.restaurants().isEmpty() ? 20 : cache.restaurants().size();
        PageInfo pageInfo = PageInfo.of(cache.page(), size, cache.totalElements());
        return RestaurantListResponse.of(cache.restaurants(), pageInfo);
    }
}
