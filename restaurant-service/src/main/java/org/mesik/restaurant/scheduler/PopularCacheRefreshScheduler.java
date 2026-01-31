package org.mesik.restaurant.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.cache.PopularCacheService;
import org.mesik.restaurant.cache.PopularRestaurantCache;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.repository.RestaurantCustomRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 인기 레스토랑 캐시 갱신 스케줄러.
 * 30분마다 카테고리별 인기 레스토랑 캐시를 갱신합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PopularCacheRefreshScheduler {

    private final PopularCacheService popularCacheService;
    private final RestaurantCustomRepository restaurantRepository;

    private static final int POPULAR_LIMIT = 100;
    private static final List<String> CATEGORIES = List.of(
            PopularRestaurantCache.ALL_CATEGORY,
            "한식",
            "양식",
            "일식",
            "중식",
            "분식",
            "카페",
            "베이커리"
    );

    /**
     * 30분마다 인기 레스토랑 캐시를 갱신합니다.
     */
    @Scheduled(fixedRate = 30, timeUnit = TimeUnit.MINUTES)
    public void refreshPopularCache() {
        log.info("Starting popular cache refresh...");

        popularCacheService.refreshAllCategories(CATEGORIES, this::fetchPopularByCategory)
                .doOnSuccess(count -> log.info("Popular cache refresh completed. {} categories refreshed.", count))
                .doOnError(error -> log.error("Popular cache refresh failed", error))
                .subscribe();
    }

    private Mono<List<RestaurantResponse>> fetchPopularByCategory(String category) {
        PageRequest pageRequest = PageRequest.of(0, POPULAR_LIMIT);

        if (PopularRestaurantCache.ALL_CATEGORY.equals(category)) {
            return restaurantRepository.findPopularSorted(pageRequest)
                    .map(RestaurantResponse::from)
                    .collectList();
        }

        return restaurantRepository.findPopularSorted(pageRequest)
                .filter(restaurant -> restaurant.getFoodTypes() != null
                        && restaurant.getFoodTypes().contains(category))
                .map(RestaurantResponse::from)
                .collectList();
    }
}
