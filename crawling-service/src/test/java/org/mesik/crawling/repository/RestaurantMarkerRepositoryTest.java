package org.mesik.crawling.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doReturn;

@DisplayName("RestaurantMarkerRepository 단위 테스트")
class RestaurantMarkerRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private HashOperations<String, Object, Object> hashOperations;
    private CpIdIndexRepository cpIdIndexRepository;
    private RestaurantMarkerRepositoryImpl markerRepository;

    private static final String MARKER_KEY_PREFIX = "restaurant:marker:";

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        hashOperations = mock(HashOperations.class);
        cpIdIndexRepository = mock(CpIdIndexRepository.class);
        doReturn(hashOperations).when(redisTemplate).opsForHash();

        markerRepository = new RestaurantMarkerRepositoryImpl(redisTemplate, cpIdIndexRepository);
    }

    @Nested
    @DisplayName("save()")
    class SaveTest {

        @Test
        @DisplayName("마커 정보가 Redis Hash로 저장된다")
        void shouldSaveMarkerInfoToRedisHash() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식"),
                    null,
                    null,
                    null,
                    null
            );

            // when
            markerRepository.save(markerInfo);

            // then
            verify(hashOperations).putAll(eq(MARKER_KEY_PREFIX + "restaurant-123"), any(Map.class));
            verify(cpIdIndexRepository).saveIndex(markerInfo);
        }

        @Test
        @DisplayName("CP ID가 있으면 CP ID 인덱스도 저장된다")
        void shouldSaveCpIdIndexWhenCpIdExists() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식"),
                    null,
                    12345L,
                    67890L,
                    11111L
            );

            // when
            markerRepository.save(markerInfo);

            // then
            verify(cpIdIndexRepository).saveIndex(markerInfo);
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTest {

        @Test
        @DisplayName("존재하는 ID로 조회 시 마커 정보를 반환한다")
        @SuppressWarnings("unchecked")
        void shouldReturnMarkerInfoWhenExists() {
            // given
            String restaurantId = "restaurant-123";
            Map<Object, Object> storedMap = new java.util.HashMap<>();
            storedMap.put("id", "restaurant-123");
            storedMap.put("name", "맛있는 식당");
            storedMap.put("address", "서울 강남구 테헤란로 123");
            storedMap.put("lat", "37.5665");
            storedMap.put("lng", "126.9780");
            storedMap.put("foodTypes", "[\"한식\",\"중식\"]");
            storedMap.put("mainCategory", "");
            storedMap.put("blueRibbonId", "");
            storedMap.put("sikSinId", "");
            storedMap.put("michelinId", "");
            doReturn(storedMap).when(hashOperations).entries(MARKER_KEY_PREFIX + restaurantId);

            // when
            Optional<RestaurantMarkerInfo> result = markerRepository.findById(restaurantId);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo("restaurant-123");
            assertThat(result.get().name()).isEqualTo("맛있는 식당");
            assertThat(result.get().address()).isEqualTo("서울 강남구 테헤란로 123");
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회 시 빈 Optional을 반환한다")
        void shouldReturnEmptyWhenNotExists() {
            // given
            String restaurantId = "non-existent";
            doReturn(Collections.emptyMap()).when(hashOperations).entries(MARKER_KEY_PREFIX + restaurantId);

            // when
            Optional<RestaurantMarkerInfo> result = markerRepository.findById(restaurantId);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByIds()")
    class FindByIdsTest {

        @Test
        @DisplayName("여러 ID로 조회 시 Pipeline을 사용하여 일괄 조회한다")
        @SuppressWarnings("unchecked")
        void shouldUsePipelineForBulkFetch() {
            // given
            List<String> ids = List.of("restaurant-1", "restaurant-2");

            Map<String, String> map1 = new java.util.HashMap<>();
            map1.put("id", "restaurant-1");
            map1.put("name", "식당1");
            map1.put("address", "주소1");
            map1.put("lat", "37.5");
            map1.put("lng", "127.0");
            map1.put("foodTypes", "[]");
            map1.put("mainCategory", "");
            map1.put("blueRibbonId", "");
            map1.put("sikSinId", "");
            map1.put("michelinId", "");

            Map<String, String> map2 = new java.util.HashMap<>();
            map2.put("id", "restaurant-2");
            map2.put("name", "식당2");
            map2.put("address", "주소2");
            map2.put("lat", "37.6");
            map2.put("lng", "127.1");
            map2.put("foodTypes", "[]");
            map2.put("mainCategory", "");
            map2.put("blueRibbonId", "");
            map2.put("sikSinId", "");
            map2.put("michelinId", "");

            when(redisTemplate.executePipelined(any(RedisCallback.class)))
                    .thenReturn(List.of(map1, map2));

            // when
            List<RestaurantMarkerInfo> result = markerRepository.findByIds(ids);

            // then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).id()).isEqualTo("restaurant-1");
            assertThat(result.get(1).id()).isEqualTo("restaurant-2");
            verify(redisTemplate).executePipelined(any(RedisCallback.class));
        }

        @Test
        @DisplayName("빈 ID 목록으로 조회 시 빈 리스트를 반환한다")
        void shouldReturnEmptyListWhenIdsEmpty() {
            // when
            List<RestaurantMarkerInfo> result = markerRepository.findByIds(Collections.emptyList());

            // then
            assertThat(result).isEmpty();
            verify(redisTemplate, never()).executePipelined(any(RedisCallback.class));
        }

        @Test
        @DisplayName("null ID 목록으로 조회 시 빈 리스트를 반환한다")
        void shouldReturnEmptyListWhenIdsNull() {
            // when
            List<RestaurantMarkerInfo> result = markerRepository.findByIds(null);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("delete()")
    class DeleteTest {

        @Test
        @DisplayName("마커 정보가 삭제된다")
        void shouldDeleteMarkerInfo() {
            // given
            String restaurantId = "restaurant-123";
            doReturn(Collections.emptyMap()).when(hashOperations).entries(MARKER_KEY_PREFIX + restaurantId);

            // when
            markerRepository.delete(restaurantId);

            // then
            verify(redisTemplate).delete(MARKER_KEY_PREFIX + restaurantId);
        }

        @Test
        @DisplayName("CP ID가 있는 마커 삭제 시 CP ID 인덱스도 삭제된다")
        void shouldDeleteCpIdIndexWhenMarkerHasCpId() {
            // given
            String restaurantId = "restaurant-123";
            Map<Object, Object> storedMap = new java.util.HashMap<>();
            storedMap.put("id", "restaurant-123");
            storedMap.put("name", "맛있는 식당");
            storedMap.put("address", "서울 강남구");
            storedMap.put("lat", "37.5665");
            storedMap.put("lng", "126.9780");
            storedMap.put("foodTypes", "[]");
            storedMap.put("mainCategory", "");
            storedMap.put("blueRibbonId", "12345");
            storedMap.put("sikSinId", "67890");
            storedMap.put("michelinId", "");
            doReturn(storedMap).when(hashOperations).entries(MARKER_KEY_PREFIX + restaurantId);

            // when
            markerRepository.delete(restaurantId);

            // then
            verify(cpIdIndexRepository).deleteIndex(any(RestaurantMarkerInfo.class));
            verify(redisTemplate).delete(MARKER_KEY_PREFIX + restaurantId);
        }
    }

    @Nested
    @DisplayName("clearAll()")
    class ClearAllTest {

        @Test
        @DisplayName("모든 마커 정보와 CP ID 인덱스가 삭제된다")
        void shouldClearAllMarkerInfoAndCpIdIndex() {
            // given
            when(redisTemplate.keys(MARKER_KEY_PREFIX + "*"))
                    .thenReturn(java.util.Set.of("restaurant:marker:1", "restaurant:marker:2"));

            // when
            markerRepository.clearAll();

            // then
            verify(redisTemplate).keys(MARKER_KEY_PREFIX + "*");
            verify(redisTemplate).delete(any(java.util.Collection.class));
            verify(cpIdIndexRepository).clearAll();
        }
    }
}
