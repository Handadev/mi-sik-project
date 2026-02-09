package org.mesik.restaurant.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveSetOperations;
import org.springframework.data.redis.core.ReactiveHashOperations;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("H3SetCacheService 테스트")
class H3SetCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, String> redisTemplate;

    @Mock
    private ReactiveSetOperations<String, String> setOperations;

    @Mock
    private ReactiveHashOperations<String, String, String> hashOperations;

    private H3SetCacheServiceImpl h3SetCacheService;

    @BeforeEach
    void setUp() {
        h3SetCacheService = new H3SetCacheServiceImpl(redisTemplate);
    }

    @Nested
    @DisplayName("getRestaurantsByViewport")
    class GetRestaurantsByViewport {

        @Test
        @DisplayName("여러 H3 셀의 레스토랑을 SUNION으로 합집합 조회한다")
        void shouldGetRestaurantsUsingSunion() {
            // given
            List<String> h3Cells = List.of("8a2830b28ffffff", "8a2830b29ffffff");
            int resolution = 8;

            when(redisTemplate.opsForSet()).thenReturn(setOperations);
            when(redisTemplate.opsForHash()).thenReturn((ReactiveHashOperations) hashOperations);

            // SUNION: 두 셀의 합집합
            when(setOperations.union(
                    eq("restaurant:h3:8:8a2830b28ffffff"),
                    eq("restaurant:h3:8:8a2830b29ffffff")
            )).thenReturn(Flux.just("rest-1", "rest-2"));

            // HGETALL: 각 레스토랑 상세 조회
            when(hashOperations.entries("restaurant:detail:rest-1"))
                    .thenReturn(Flux.fromIterable(createDetailMap("rest-1", "맛집1", "서울 강남구").entrySet())
                            .map(e -> (Map.Entry<String, String>) e));
            when(hashOperations.entries("restaurant:detail:rest-2"))
                    .thenReturn(Flux.fromIterable(createDetailMap("rest-2", "맛집2", "서울 서초구").entrySet())
                            .map(e -> (Map.Entry<String, String>) e));

            // when
            Mono<List<RestaurantResponse>> result = h3SetCacheService.getRestaurantsByViewport(h3Cells, resolution);

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(2);
                        assertThat(restaurants.get(0).id()).isIn("rest-1", "rest-2");
                        assertThat(restaurants.get(1).id()).isIn("rest-1", "rest-2");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("H3 셀이 하나일 때 SMEMBERS로 조회한다")
        void shouldUseSMembersForSingleCell() {
            // given
            List<String> h3Cells = List.of("8a2830b28ffffff");
            int resolution = 8;

            when(redisTemplate.opsForSet()).thenReturn(setOperations);
            when(redisTemplate.opsForHash()).thenReturn((ReactiveHashOperations) hashOperations);

            when(setOperations.members("restaurant:h3:8:8a2830b28ffffff"))
                    .thenReturn(Flux.just("rest-1"));

            when(hashOperations.entries("restaurant:detail:rest-1"))
                    .thenReturn(Flux.fromIterable(createDetailMap("rest-1", "맛집1", "서울 강남구").entrySet())
                            .map(e -> (Map.Entry<String, String>) e));

            // when
            Mono<List<RestaurantResponse>> result = h3SetCacheService.getRestaurantsByViewport(h3Cells, resolution);

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(1);
                        assertThat(restaurants.get(0).name()).isEqualTo("맛집1");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 H3 셀 목록이면 빈 결과를 반환한다")
        void shouldReturnEmptyForEmptyH3Cells() {
            // given
            List<String> h3Cells = List.of();

            // when
            Mono<List<RestaurantResponse>> result = h3SetCacheService.getRestaurantsByViewport(h3Cells, 8);

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> assertThat(restaurants).isEmpty())
                    .verifyComplete();
        }

        @Test
        @DisplayName("H3 SET에 ID가 없으면 빈 결과를 반환한다")
        void shouldReturnEmptyWhenNoIdsInSet() {
            // given
            List<String> h3Cells = List.of("8a2830b28ffffff");
            int resolution = 8;

            when(redisTemplate.opsForSet()).thenReturn(setOperations);

            when(setOperations.members("restaurant:h3:8:8a2830b28ffffff"))
                    .thenReturn(Flux.empty());

            // when
            Mono<List<RestaurantResponse>> result = h3SetCacheService.getRestaurantsByViewport(h3Cells, resolution);

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> assertThat(restaurants).isEmpty())
                    .verifyComplete();
        }

        @Test
        @DisplayName("Detail Hash가 비어있는 레스토랑은 건너뛴다")
        void shouldSkipEmptyDetailHash() {
            // given
            List<String> h3Cells = List.of("8a2830b28ffffff");
            int resolution = 8;

            when(redisTemplate.opsForSet()).thenReturn(setOperations);
            when(redisTemplate.opsForHash()).thenReturn((ReactiveHashOperations) hashOperations);

            when(setOperations.members("restaurant:h3:8:8a2830b28ffffff"))
                    .thenReturn(Flux.just("rest-1", "rest-missing"));

            when(hashOperations.entries("restaurant:detail:rest-1"))
                    .thenReturn(Flux.fromIterable(createDetailMap("rest-1", "맛집1", "서울").entrySet())
                            .map(e -> (Map.Entry<String, String>) e));

            // rest-missing은 비어있는 Hash
            when(hashOperations.entries("restaurant:detail:rest-missing"))
                    .thenReturn(Flux.empty());

            // when
            Mono<List<RestaurantResponse>> result = h3SetCacheService.getRestaurantsByViewport(h3Cells, resolution);

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(1);
                        assertThat(restaurants.get(0).id()).isEqualTo("rest-1");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("RestaurantResponse 변환")
    class ResponseConversion {

        @Test
        @DisplayName("Detail Hash에서 RestaurantResponse로 올바르게 변환한다")
        void shouldConvertDetailMapToRestaurantResponse() {
            // given
            Map<String, String> detailMap = createFullDetailMap();

            // when
            RestaurantResponse response = RestaurantResponse.fromDetailMap(detailMap);

            // then
            assertThat(response.id()).isEqualTo("test-id");
            assertThat(response.name()).isEqualTo("테스트 맛집");
            assertThat(response.address()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(response.coordinates().latitude()).isEqualTo(37.4979);
            assertThat(response.coordinates().longitude()).isEqualTo(127.0276);
            assertThat(response.foodTypes()).containsExactly("한식", "분식");
            assertThat(response.mainCategory()).isNotNull();
            assertThat(response.score()).isNotNull();
            assertThat(response.score().sikSin().userScore()).isEqualTo(4.5);
            assertThat(response.score().blueRibbon().ribbonCount().getRibbonCount()).isEqualTo(3);
            assertThat(response.avgRating()).isEqualTo(4.2);
            assertThat(response.reviewCount()).isEqualTo(150L);
        }

        @Test
        @DisplayName("빈 값이 있는 Detail Map에서도 null 안전하게 변환한다")
        void shouldHandleEmptyValuesGracefully() {
            // given
            Map<String, String> detailMap = createDetailMap("id-1", "맛집", "주소");

            // when
            RestaurantResponse response = RestaurantResponse.fromDetailMap(detailMap);

            // then
            assertThat(response.id()).isEqualTo("id-1");
            assertThat(response.name()).isEqualTo("맛집");
            assertThat(response.score()).isNull();
            assertThat(response.avgRating()).isNull();
            assertThat(response.reviewCount()).isNull();
        }
    }

    // Helper methods

    private Map<String, String> createDetailMap(String id, String name, String address) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("address", address);
        map.put("lat", "37.4979");
        map.put("lng", "127.0276");
        map.put("foodTypes", "[]");
        map.put("mainCategory", "");
        map.put("blueRibbonId", "");
        map.put("sikSinId", "");
        map.put("michelinId", "");
        map.put("ribbonCount", "");
        map.put("sikSinCount", "");
        map.put("userScore", "");
        map.put("michelinType", "");
        map.put("isGreenStar", "");
        map.put("avgRating", "");
        map.put("reviewCount", "");
        return map;
    }

    private Map<String, String> createFullDetailMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("id", "test-id");
        map.put("name", "테스트 맛집");
        map.put("address", "서울 강남구 테헤란로 123");
        map.put("lat", "37.4979");
        map.put("lng", "127.0276");
        map.put("foodTypes", "[\"한식\",\"분식\"]");
        map.put("mainCategory", "KOREAN");
        map.put("blueRibbonId", "100");
        map.put("sikSinId", "200");
        map.put("michelinId", "300");
        map.put("ribbonCount", "3");
        map.put("sikSinCount", "50");
        map.put("userScore", "4.5");
        map.put("michelinType", "ONE_STAR");
        map.put("isGreenStar", "true");
        map.put("avgRating", "4.2");
        map.put("reviewCount", "150");
        return map;
    }
}
