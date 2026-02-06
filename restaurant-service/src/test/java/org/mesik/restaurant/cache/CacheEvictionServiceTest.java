package org.mesik.restaurant.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.domain.document.H3Index;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("CacheEvictionService 테스트")
class CacheEvictionServiceTest {

    @Mock
    private RegionalCacheService regionalCacheService;

    @Mock
    private MarkerCacheService markerCacheService;

    @Mock
    private ViewportCacheService viewportCacheService;

    @Mock
    private RestaurantRepository restaurantRepository;

    private CacheEvictionService cacheEvictionService;

    private static final String RESTAURANT_ID = "rest-001";

    @BeforeEach
    void setUp() {
        cacheEvictionService = new CacheEvictionServiceImpl(
                regionalCacheService,
                markerCacheService,
                viewportCacheService,
                restaurantRepository
        );
    }

    private Restaurant createSampleRestaurant() {
        return Restaurant.builder()
                .id(RESTAURANT_ID)
                .name("테스트 레스토랑")
                .coordinates(new GeoJsonPoint(126.978, 37.5665))
                .foodTypes(List.of("한식"))
                .h3Index(H3Index.builder()
                        .resFive("8530e1d9fffffff")
                        .resSix("8630e1d9fffffff")
                        .resSeven("8730e1d9fffffff")
                        .resEight("8830e1d9fffffff")
                        .build())
                .build();
    }

    @Nested
    @DisplayName("evictCachesForRestaurant 메서드")
    class EvictCachesForRestaurantTests {

        @Test
        @DisplayName("레스토랑의 모든 H3 해상도 캐시를 무효화한다")
        void evictCachesForRestaurant_evictsAllResolutions() {
            // given
            Restaurant restaurant = createSampleRestaurant();

            given(restaurantRepository.findById(RESTAURANT_ID)).willReturn(Mono.just(restaurant));
            given(regionalCacheService.evictByH3Index(anyString())).willReturn(Mono.just(1L));
            given(markerCacheService.evictByH3Index(anyString())).willReturn(Mono.just(1L));
            given(viewportCacheService.evictByH3Index(anyString())).willReturn(Mono.just(1L));

            // when
            Mono<Long> result = cacheEvictionService.evictCachesForRestaurant(RESTAURANT_ID);

            // then
            StepVerifier.create(result)
                    .expectNext(12L)  // 4개 해상도 × 3개 서비스
                    .verifyComplete();

            verify(regionalCacheService, times(4)).evictByH3Index(anyString());
            verify(markerCacheService, times(4)).evictByH3Index(anyString());
            verify(viewportCacheService, times(4)).evictByH3Index(anyString());
        }

        @Test
        @DisplayName("레스토랑이 없으면 0 반환")
        void evictCachesForRestaurant_restaurantNotFound_returnsZero() {
            // given
            given(restaurantRepository.findById(RESTAURANT_ID)).willReturn(Mono.empty());

            // when
            Mono<Long> result = cacheEvictionService.evictCachesForRestaurant(RESTAURANT_ID);

            // then
            StepVerifier.create(result)
                    .expectNext(0L)
                    .verifyComplete();

            verify(regionalCacheService, never()).evictByH3Index(anyString());
            verify(markerCacheService, never()).evictByH3Index(anyString());
            verify(viewportCacheService, never()).evictByH3Index(anyString());
        }

        @Test
        @DisplayName("H3 인덱스가 없으면 0 반환")
        void evictCachesForRestaurant_noH3Index_returnsZero() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id(RESTAURANT_ID)
                    .name("테스트 레스토랑")
                    .coordinates(new GeoJsonPoint(126.978, 37.5665))
                    .h3Index(null)
                    .build();

            given(restaurantRepository.findById(RESTAURANT_ID)).willReturn(Mono.just(restaurant));

            // when
            Mono<Long> result = cacheEvictionService.evictCachesForRestaurant(RESTAURANT_ID);

            // then
            StepVerifier.create(result)
                    .expectNext(0L)
                    .verifyComplete();

            verify(regionalCacheService, never()).evictByH3Index(anyString());
            verify(markerCacheService, never()).evictByH3Index(anyString());
            verify(viewportCacheService, never()).evictByH3Index(anyString());
        }
    }

    @Nested
    @DisplayName("evictCachesForH3Index 메서드")
    class EvictCachesForH3IndexTests {

        @Test
        @DisplayName("특정 H3 인덱스의 캐시를 무효화한다")
        void evictCachesForH3Index_evictsBothServices() {
            // given
            String h3Index = "8530e1d9fffffff";

            given(regionalCacheService.evictByH3Index(h3Index)).willReturn(Mono.just(2L));
            given(markerCacheService.evictByH3Index(h3Index)).willReturn(Mono.just(3L));
            given(viewportCacheService.evictByH3Index(h3Index)).willReturn(Mono.just(1L));

            // when
            Mono<Long> result = cacheEvictionService.evictCachesForH3Index(h3Index);

            // then
            StepVerifier.create(result)
                    .expectNext(6L)
                    .verifyComplete();

            verify(regionalCacheService).evictByH3Index(h3Index);
            verify(markerCacheService).evictByH3Index(h3Index);
            verify(viewportCacheService).evictByH3Index(h3Index);
        }
    }
}
