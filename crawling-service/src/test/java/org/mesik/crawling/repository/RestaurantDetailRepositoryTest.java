package org.mesik.crawling.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.RestaurantDetailInfo;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("RestaurantDetailRepository 단위 테스트")
class RestaurantDetailRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private HashOperations<String, Object, Object> hashOperations;
    private CpIdIndexRepository cpIdIndexRepository;
    private RestaurantDetailRepositoryImpl detailRepository;

    private static final String DETAIL_KEY_PREFIX = "restaurant:detail:";

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        hashOperations = mock(HashOperations.class);
        cpIdIndexRepository = mock(CpIdIndexRepository.class);
        doReturn(hashOperations).when(redisTemplate).opsForHash();

        detailRepository = new RestaurantDetailRepositoryImpl(redisTemplate, cpIdIndexRepository);
    }

    @Nested
    @DisplayName("save()")
    class SaveTest {

        @Test
        @DisplayName("상세 정보가 Redis Hash로 저장된다 (접미사 없음)")
        void shouldSaveDetailInfoToRedisHash() {
            // given
            RestaurantDetailInfo detailInfo = createDetailInfo("restaurant-123");

            // when
            detailRepository.save(detailInfo, "");

            // then
            verify(hashOperations).putAll(eq(DETAIL_KEY_PREFIX + "restaurant-123"), any(Map.class));
            verify(cpIdIndexRepository).saveIndex(any(RestaurantMarkerInfo.class));
        }

        @Test
        @DisplayName("':new' 접미사로 저장할 수 있다")
        void shouldSaveWithNewSuffix() {
            // given
            RestaurantDetailInfo detailInfo = createDetailInfo("restaurant-123");

            // when
            detailRepository.save(detailInfo, ":new");

            // then
            verify(hashOperations).putAll(eq(DETAIL_KEY_PREFIX + "restaurant-123:new"), any(Map.class));
            // :new 접미사 사용 시 CP ID 인덱스는 저장하지 않음
            verify(cpIdIndexRepository, never()).saveIndex(any(RestaurantMarkerInfo.class));
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTest {

        @Test
        @DisplayName("존재하는 ID로 조회 시 상세 정보를 반환한다")
        @SuppressWarnings("unchecked")
        void shouldReturnDetailInfoWhenExists() {
            // given
            String restaurantId = "restaurant-123";
            Map<Object, Object> storedMap = createStoredMap();
            doReturn(storedMap).when(hashOperations).entries(DETAIL_KEY_PREFIX + restaurantId);

            // when
            Optional<RestaurantDetailInfo> result = detailRepository.findById(restaurantId);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo("restaurant-123");
            assertThat(result.get().name()).isEqualTo("맛있는 식당");
            assertThat(result.get().ribbonCount()).isEqualTo("3");
            assertThat(result.get().userScore()).isEqualTo(4.2);
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회 시 빈 Optional을 반환한다")
        void shouldReturnEmptyWhenNotExists() {
            // given
            String restaurantId = "non-existent";
            doReturn(Collections.emptyMap()).when(hashOperations).entries(DETAIL_KEY_PREFIX + restaurantId);

            // when
            Optional<RestaurantDetailInfo> result = detailRepository.findById(restaurantId);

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

            Map<String, String> map1 = createStringMap("restaurant-1", "식당1");
            Map<String, String> map2 = createStringMap("restaurant-2", "식당2");

            when(redisTemplate.executePipelined(any(RedisCallback.class)))
                    .thenReturn(List.of(map1, map2));

            // when
            List<RestaurantDetailInfo> result = detailRepository.findByIds(ids);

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
            List<RestaurantDetailInfo> result = detailRepository.findByIds(Collections.emptyList());

            // then
            assertThat(result).isEmpty();
            verify(redisTemplate, never()).executePipelined(any(RedisCallback.class));
        }

        @Test
        @DisplayName("null ID 목록으로 조회 시 빈 리스트를 반환한다")
        void shouldReturnEmptyListWhenIdsNull() {
            // when
            List<RestaurantDetailInfo> result = detailRepository.findByIds(null);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("delete()")
    class DeleteTest {

        @Test
        @DisplayName("상세 정보가 삭제된다")
        void shouldDeleteDetailInfo() {
            // given
            String restaurantId = "restaurant-123";
            doReturn(Collections.emptyMap()).when(hashOperations).entries(DETAIL_KEY_PREFIX + restaurantId);

            // when
            detailRepository.delete(restaurantId);

            // then
            verify(redisTemplate).delete(DETAIL_KEY_PREFIX + restaurantId);
        }
    }

    @Nested
    @DisplayName("clearAll()")
    class ClearAllTest {

        @Test
        @DisplayName("모든 상세 정보와 CP ID 인덱스가 삭제된다")
        void shouldClearAllDetailInfoAndCpIdIndex() {
            // given
            when(redisTemplate.keys(DETAIL_KEY_PREFIX + "*"))
                    .thenReturn(java.util.Set.of("restaurant:detail:1", "restaurant:detail:2"));

            // when
            detailRepository.clearAll();

            // then
            verify(redisTemplate).keys(DETAIL_KEY_PREFIX + "*");
            verify(redisTemplate).delete(any(java.util.Collection.class));
            verify(cpIdIndexRepository).clearAll();
        }
    }

    private RestaurantDetailInfo createDetailInfo(String id) {
        return new RestaurantDetailInfo(
                id, "맛있는 식당", "서울 강남구 테헤란로 123",
                37.5665, 126.9780,
                List.of("한식", "중식"), MainCategory.KOREAN,
                12345L, 67890L, 11111L,
                "3", 100, 4.2, "ONE_STAR", true,
                4.5, 150L
        );
    }

    private Map<Object, Object> createStoredMap() {
        Map<Object, Object> map = new HashMap<>();
        map.put("id", "restaurant-123");
        map.put("name", "맛있는 식당");
        map.put("address", "서울 강남구 테헤란로 123");
        map.put("lat", "37.5665");
        map.put("lng", "126.978");
        map.put("foodTypes", "[\"한식\",\"중식\"]");
        map.put("mainCategory", "KOREAN");
        map.put("blueRibbonId", "12345");
        map.put("sikSinId", "67890");
        map.put("michelinId", "11111");
        map.put("ribbonCount", "3");
        map.put("sikSinCount", "100");
        map.put("userScore", "4.2");
        map.put("michelinType", "ONE_STAR");
        map.put("isGreenStar", "true");
        map.put("avgRating", "4.5");
        map.put("reviewCount", "150");
        return map;
    }

    private Map<String, String> createStringMap(String id, String name) {
        Map<String, String> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("address", "주소");
        map.put("lat", "37.5");
        map.put("lng", "127.0");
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
}
