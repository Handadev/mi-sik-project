package org.mesik.restaurant.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 인기 레스토랑 캐시 서비스 구현체.
 * ReactiveRedisTemplate을 사용하여 카테고리별 인기 레스토랑 목록을 캐싱합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PopularCacheServiceImpl implements PopularCacheService {

    private final ReactiveRedisTemplate<String, PopularRestaurantCache> redisTemplate;
    private final CacheProperties cacheProperties;

    @Override
    public Mono<List<RestaurantResponse>> getPopularByCategory(
            String category,
            int limit,
            Supplier<Mono<List<RestaurantResponse>>> dataFetcher) {

        String cacheKey = RestaurantCacheKeys.popularByCategory(category);

        return redisTemplate.opsForValue().get(cacheKey)
                .map(PopularRestaurantCache::restaurants)
                .switchIfEmpty(
                        dataFetcher.get()
                                .flatMap(restaurants -> cacheAndReturn(cacheKey, category, restaurants))
                )
                .doOnNext(restaurants -> log.debug("Popular cache response for category={}: {} items",
                        category, restaurants.size()));
    }

    @Override
    public Mono<Long> refreshAllCategories(
            List<String> categories,
            Function<String, Mono<List<RestaurantResponse>>> dataFetcher) {

        return Flux.fromIterable(categories)
                .flatMap(category ->
                        dataFetcher.apply(category)
                                .flatMap(restaurants -> {
                                    String cacheKey = RestaurantCacheKeys.popularByCategory(category);
                                    PopularRestaurantCache cache = PopularRestaurantCache.of(category, restaurants);
                                    return redisTemplate.opsForValue()
                                            .set(cacheKey, cache, cacheProperties.getTtl().getCold())
                                            .thenReturn(1L);
                                })
                                .doOnSuccess(v -> log.info("Refreshed popular cache for category={}", category))
                )
                .reduce(0L, Long::sum)
                .doOnSuccess(count -> log.info("Refreshed {} popular caches", count));
    }

    @Override
    public Mono<Boolean> evictByCategory(String category) {
        String cacheKey = RestaurantCacheKeys.popularByCategory(category);

        return redisTemplate.delete(cacheKey)
                .map(count -> count > 0)
                .doOnSuccess(deleted -> {
                    if (deleted) {
                        log.info("Evicted popular cache for category={}", category);
                    }
                });
    }

    private Mono<List<RestaurantResponse>> cacheAndReturn(
            String cacheKey,
            String category,
            List<RestaurantResponse> restaurants) {

        PopularRestaurantCache cache = PopularRestaurantCache.of(category, restaurants);

        return redisTemplate.opsForValue()
                .set(cacheKey, cache, cacheProperties.getTtl().getCold())
                .thenReturn(restaurants)
                .doOnSuccess(r -> log.debug("Cached popular data for category={}", category));
    }
}
