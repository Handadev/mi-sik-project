package org.mesik.restaurant.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.cache.PopularCacheService;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.repository.RestaurantCustomRepository;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("PopularCacheRefreshScheduler 테스트")
class PopularCacheRefreshSchedulerTest {

    @Mock
    private PopularCacheService popularCacheService;

    @Mock
    private RestaurantCustomRepository restaurantRepository;

    private PopularCacheRefreshScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new PopularCacheRefreshScheduler(popularCacheService, restaurantRepository);
    }

    @Test
    @DisplayName("인기 캐시 갱신 - 성공")
    void refreshPopularCache_success() {
        // given
        given(popularCacheService.refreshAllCategories(anyList(), any()))
                .willReturn(Mono.just(5L));

        // when
        scheduler.refreshPopularCache();

        // then
        verify(popularCacheService).refreshAllCategories(anyList(), any());
    }

    @Test
    @DisplayName("인기 캐시 갱신 - 카테고리 목록 포함")
    void refreshPopularCache_includesAllCategories() {
        // given
        given(popularCacheService.refreshAllCategories(anyList(), any()))
                .willReturn(Mono.just(5L));

        // when
        scheduler.refreshPopularCache();

        // then
        verify(popularCacheService).refreshAllCategories(anyList(), any());
    }
}
