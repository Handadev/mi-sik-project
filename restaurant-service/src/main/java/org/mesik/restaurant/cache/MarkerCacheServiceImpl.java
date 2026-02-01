package org.mesik.restaurant.cache;

import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.domain.document.Restaurant;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * H3 인덱스 기반 마커 캐시 서비스 구현체.
 * ReactiveRedisTemplate을 사용하여 지역별 마커 정보를 캐싱합니다.
 */
@Slf4j
@Service
public class MarkerCacheServiceImpl implements MarkerCacheService {

    private final ReactiveRedisTemplate<String, H3MarkerCache> redisTemplate;
    private final CacheProperties cacheProperties;

    public MarkerCacheServiceImpl(
            @Qualifier("markerCacheRedisTemplate") ReactiveRedisTemplate<String, H3MarkerCache> redisTemplate,
            CacheProperties cacheProperties) {
        this.redisTemplate = redisTemplate;
        this.cacheProperties = cacheProperties;
    }

    /**
     * 줌 레벨을 H3 해상도로 변환합니다.
     *
     * @param zoom 지도 줌 레벨
     * @return H3 해상도 (5-8)
     */
    public static int zoomToResolution(int zoom) {
        if (zoom < 10) {
            return 5;  // 광역 뷰 (~5km)
        } else if (zoom < 13) {
            return 6;  // 도시 뷰 (~1km)
        } else if (zoom < 15) {
            return 7;  // 동네 뷰 (~200m)
        } else {
            return 8;  // 상세 뷰 (~40m)
        }
    }

    @Override
    public Mono<H3MarkerCache> getCachedOrFetch(
            String h3Index,
            int resolution,
            Supplier<Mono<List<Restaurant>>> dataFetcher) {

        String cacheKey = RestaurantCacheKeys.markerH3(resolution, h3Index);

        return redisTemplate.opsForValue().get(cacheKey)
                .switchIfEmpty(
                        dataFetcher.get()
                                .flatMap(restaurants -> cacheAndReturn(cacheKey, h3Index, resolution, restaurants))
                )
                .doOnNext(cache -> log.debug("Marker cache response for h3={}, res={}: {} markers",
                        h3Index, resolution, cache.size()));
    }

    @Override
    public Flux<H3MarkerCache> getMarkersForMultipleH3(
            List<String> h3Indexes,
            int resolution,
            Function<String, Mono<List<Restaurant>>> dataFetcher) {

        return Flux.fromIterable(h3Indexes)
                .flatMap(h3Index -> getCachedOrFetch(
                        h3Index,
                        resolution,
                        () -> dataFetcher.apply(h3Index)
                ));
    }

    @Override
    public Mono<Long> evictByH3Index(String h3Index) {
        String pattern = RestaurantCacheKeys.markerH3Pattern(h3Index);

        return redisTemplate.keys(pattern)
                .flatMap(redisTemplate::delete)
                .reduce(0L, Long::sum)
                .doOnNext(count -> log.info("Evicted {} marker cache entries for h3={}", count, h3Index));
    }

    private Mono<H3MarkerCache> cacheAndReturn(
            String cacheKey,
            String h3Index,
            int resolution,
            List<Restaurant> restaurants) {

        List<MarkerCacheEntry> markers = restaurants.stream()
                .filter(r -> r.getCoordinates() != null)
                .map(MarkerCacheEntry::from)
                .toList();

        H3MarkerCache cache = H3MarkerCache.of(h3Index, resolution, markers);

        return redisTemplate.opsForValue()
                .set(cacheKey, cache, cacheProperties.getTtl().getHot())
                .thenReturn(cache)
                .doOnSuccess(c -> log.debug("Cached {} markers for h3={}, res={}", markers.size(), h3Index, resolution));
    }
}
