package org.mesik.restaurant.cache;

import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * H3 인덱스 기반 뷰포트 캐시 서비스 구현체.
 * ReactiveRedisTemplate을 사용하여 뷰포트별 레스토랑 정보를 캐싱합니다.
 */
@Slf4j
@Service
public class ViewportCacheServiceImpl implements ViewportCacheService {

    private final ReactiveRedisTemplate<String, H3ViewportCache> redisTemplate;
    private final CacheProperties cacheProperties;

    public ViewportCacheServiceImpl(
            @Qualifier("viewportCacheRedisTemplate") ReactiveRedisTemplate<String, H3ViewportCache> redisTemplate,
            CacheProperties cacheProperties) {
        this.redisTemplate = redisTemplate;
        this.cacheProperties = cacheProperties;
    }

    @Override
    public Mono<H3ViewportCache> getCachedOrFetch(
            String h3Index, int resolution, Supplier<Mono<List<Restaurant>>> dataFetcher) {
        String cacheKey = RestaurantCacheKeys.viewportH3(resolution, h3Index);

        return redisTemplate.opsForValue().get(cacheKey)
                .switchIfEmpty(
                        dataFetcher.get()
                                .flatMap(restaurants -> cacheAndReturn(cacheKey, h3Index, resolution, restaurants))
                )
                .doOnNext(cache -> log.debug("Viewport cache response for h3={}, res={}: {} restaurants",
                        h3Index, resolution, cache.size()));
    }

    @Override
    public Flux<H3ViewportCache> getForMultipleH3(
            List<String> h3Indexes, int resolution, Function<String, Mono<List<Restaurant>>> dataFetcher) {
        return Flux.fromIterable(h3Indexes)
                .flatMap(h3Index -> getCachedOrFetch(h3Index, resolution, () -> dataFetcher.apply(h3Index)));
    }

    @Override
    public Mono<Long> evictByH3Index(String h3Index) {
        String pattern = RestaurantCacheKeys.viewportH3Pattern(h3Index);
        return redisTemplate.keys(pattern)
                .flatMap(redisTemplate::delete)
                .reduce(0L, Long::sum)
                .doOnNext(count -> log.info("Evicted {} viewport cache entries for h3={}", count, h3Index));
    }

    private Mono<H3ViewportCache> cacheAndReturn(
            String cacheKey, String h3Index, int resolution, List<Restaurant> restaurants) {
        List<RestaurantResponse> responses = restaurants.stream()
                .filter(r -> r.getCoordinates() != null)
                .map(RestaurantResponse::from)
                .toList();

        H3ViewportCache cache = H3ViewportCache.of(h3Index, resolution, responses);

        return redisTemplate.opsForValue()
                .set(cacheKey, cache, cacheProperties.getTtl().getHot())
                .thenReturn(cache)
                .doOnSuccess(c -> log.debug("Cached {} restaurants for viewport h3={}, res={}",
                        responses.size(), h3Index, resolution));
    }
}
