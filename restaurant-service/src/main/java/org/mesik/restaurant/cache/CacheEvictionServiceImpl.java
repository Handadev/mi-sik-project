package org.mesik.restaurant.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.domain.document.H3Index;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * 캐시 무효화 서비스 구현체.
 * 레스토랑 변경 시 Regional 캐시와 Marker 캐시를 모두 무효화합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheEvictionServiceImpl implements CacheEvictionService {

    private final RegionalCacheService regionalCacheService;
    private final MarkerCacheService markerCacheService;
    private final ViewportCacheService viewportCacheService;
    private final RestaurantRepository restaurantRepository;

    @Override
    public Mono<Long> evictCachesForRestaurant(String restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .flatMap(restaurant -> {
                    H3Index h3Index = restaurant.getH3Index();
                    if (h3Index == null) {
                        log.debug("No H3 index for restaurant {}, skipping cache eviction", restaurantId);
                        return Mono.just(0L);
                    }

                    List<String> h3Indexes = extractAllH3Indexes(h3Index);
                    return evictAllCaches(h3Indexes);
                })
                .defaultIfEmpty(0L)
                .doOnSuccess(count -> log.info("Evicted {} cache entries for restaurant {}", count, restaurantId));
    }

    @Override
    public Mono<Long> evictCachesForH3Index(String h3Index) {
        return Mono.zip(
                regionalCacheService.evictByH3Index(h3Index),
                markerCacheService.evictByH3Index(h3Index),
                viewportCacheService.evictByH3Index(h3Index)
        ).map(tuple -> tuple.getT1() + tuple.getT2() + tuple.getT3());
    }

    private List<String> extractAllH3Indexes(H3Index h3Index) {
        List<String> indexes = new ArrayList<>();
        if (h3Index.getResFive() != null) indexes.add(h3Index.getResFive());
        if (h3Index.getResSix() != null) indexes.add(h3Index.getResSix());
        if (h3Index.getResSeven() != null) indexes.add(h3Index.getResSeven());
        if (h3Index.getResEight() != null) indexes.add(h3Index.getResEight());
        return indexes;
    }

    private Mono<Long> evictAllCaches(List<String> h3Indexes) {
        return Flux.fromIterable(h3Indexes)
                .flatMap(h3Index -> Mono.zip(
                        regionalCacheService.evictByH3Index(h3Index),
                        markerCacheService.evictByH3Index(h3Index),
                        viewportCacheService.evictByH3Index(h3Index)
                ).map(tuple -> tuple.getT1() + tuple.getT2() + tuple.getT3()))
                .reduce(0L, Long::sum);
    }
}
