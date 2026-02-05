package org.mesik.crawling.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("CpIdIndexRepository 단위 테스트")
class CpIdIndexRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private HashOperations<String, Object, Object> hashOperations;
    private CpIdIndexRepositoryImpl cpIdIndexRepository;

    private static final String CP_INDEX_KEY = "restaurant:cpindex";

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        hashOperations = mock(HashOperations.class);
        doReturn(hashOperations).when(redisTemplate).opsForHash();

        cpIdIndexRepository = new CpIdIndexRepositoryImpl(redisTemplate);
    }

    @Nested
    @DisplayName("saveIndex()")
    class SaveIndexTest {

        @Test
        @DisplayName("blueRibbonId가 있으면 인덱스에 저장된다")
        void shouldSaveBlueRibbonIdToIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    12345L,
                    null,
                    null
            );

            // when
            cpIdIndexRepository.saveIndex(markerInfo);

            // then
            verify(hashOperations).put(CP_INDEX_KEY, "blueribbon:12345", "restaurant-123");
            verify(hashOperations, never()).put(eq(CP_INDEX_KEY), contains("siksin:"), anyString());
            verify(hashOperations, never()).put(eq(CP_INDEX_KEY), contains("michelin:"), anyString());
        }

        @Test
        @DisplayName("sikSinId가 있으면 인덱스에 저장된다")
        void shouldSaveSikSinIdToIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-456",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    null,
                    67890L,
                    null
            );

            // when
            cpIdIndexRepository.saveIndex(markerInfo);

            // then
            verify(hashOperations).put(CP_INDEX_KEY, "siksin:67890", "restaurant-456");
        }

        @Test
        @DisplayName("michelinId가 있으면 인덱스에 저장된다")
        void shouldSaveMichelinIdToIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-789",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    null,
                    null,
                    11111L
            );

            // when
            cpIdIndexRepository.saveIndex(markerInfo);

            // then
            verify(hashOperations).put(CP_INDEX_KEY, "michelin:11111", "restaurant-789");
        }

        @Test
        @DisplayName("모든 cpId가 있으면 모두 인덱스에 저장된다")
        void shouldSaveAllCpIdsToIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-all",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L
            );

            // when
            cpIdIndexRepository.saveIndex(markerInfo);

            // then
            verify(hashOperations).put(CP_INDEX_KEY, "blueribbon:12345", "restaurant-all");
            verify(hashOperations).put(CP_INDEX_KEY, "siksin:67890", "restaurant-all");
            verify(hashOperations).put(CP_INDEX_KEY, "michelin:11111", "restaurant-all");
        }

        @Test
        @DisplayName("모든 cpId가 null이면 아무것도 저장하지 않는다")
        void shouldNotSaveWhenAllCpIdsAreNull() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-none",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    null,
                    null,
                    null
            );

            // when
            cpIdIndexRepository.saveIndex(markerInfo);

            // then
            verify(hashOperations, never()).put(anyString(), anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("findByCpIds()")
    class FindByCpIdsTest {

        @Test
        @DisplayName("blueRibbonId로 매칭되면 해당 restaurantId를 반환한다")
        void shouldReturnRestaurantIdWhenBlueRibbonIdMatches() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "blueribbon:12345")).thenReturn("restaurant-123");

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(12345L, null, null);

            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo("restaurant-123");
        }

        @Test
        @DisplayName("sikSinId로 매칭되면 해당 restaurantId를 반환한다")
        void shouldReturnRestaurantIdWhenSikSinIdMatches() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "siksin:67890")).thenReturn("restaurant-456");

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(null, 67890L, null);

            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo("restaurant-456");
        }

        @Test
        @DisplayName("michelinId로 매칭되면 해당 restaurantId를 반환한다")
        void shouldReturnRestaurantIdWhenMichelinIdMatches() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "michelin:11111")).thenReturn("restaurant-789");

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(null, null, 11111L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo("restaurant-789");
        }

        @Test
        @DisplayName("blueRibbonId가 우선 순위가 가장 높다")
        void shouldPrioritizeBlueRibbonId() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "blueribbon:12345")).thenReturn("restaurant-blue");

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(12345L, 67890L, 11111L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo("restaurant-blue");
            verify(hashOperations, never()).get(CP_INDEX_KEY, "siksin:67890");
            verify(hashOperations, never()).get(CP_INDEX_KEY, "michelin:11111");
        }

        @Test
        @DisplayName("blueRibbonId가 없고 sikSinId가 있으면 sikSinId로 조회한다")
        void shouldFallbackToSikSinIdWhenBlueRibbonIdNotFound() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "blueribbon:12345")).thenReturn(null);
            when(hashOperations.get(CP_INDEX_KEY, "siksin:67890")).thenReturn("restaurant-siksin");

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(12345L, 67890L, 11111L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo("restaurant-siksin");
        }

        @Test
        @DisplayName("모든 cpId가 null이면 빈 Optional을 반환한다")
        void shouldReturnEmptyWhenAllCpIdsAreNull() {
            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(null, null, null);

            // then
            assertThat(result).isEmpty();
            verify(hashOperations, never()).get(anyString(), anyString());
        }

        @Test
        @DisplayName("모든 cpId가 인덱스에 없으면 빈 Optional을 반환한다")
        void shouldReturnEmptyWhenNoCpIdMatches() {
            // given
            when(hashOperations.get(CP_INDEX_KEY, "blueribbon:12345")).thenReturn(null);
            when(hashOperations.get(CP_INDEX_KEY, "siksin:67890")).thenReturn(null);
            when(hashOperations.get(CP_INDEX_KEY, "michelin:11111")).thenReturn(null);

            // when
            Optional<String> result = cpIdIndexRepository.findByCpIds(12345L, 67890L, 11111L);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("deleteIndex()")
    class DeleteIndexTest {

        @Test
        @DisplayName("blueRibbonId가 있으면 인덱스에서 삭제된다")
        void shouldDeleteBlueRibbonIdFromIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    12345L,
                    null,
                    null
            );

            // when
            cpIdIndexRepository.deleteIndex(markerInfo);

            // then
            verify(hashOperations).delete(CP_INDEX_KEY, "blueribbon:12345");
        }

        @Test
        @DisplayName("모든 cpId가 있으면 모두 삭제된다")
        void shouldDeleteAllCpIdsFromIndex() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-all",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L
            );

            // when
            cpIdIndexRepository.deleteIndex(markerInfo);

            // then
            verify(hashOperations).delete(CP_INDEX_KEY, "blueribbon:12345");
            verify(hashOperations).delete(CP_INDEX_KEY, "siksin:67890");
            verify(hashOperations).delete(CP_INDEX_KEY, "michelin:11111");
        }

        @Test
        @DisplayName("모든 cpId가 null이면 아무것도 삭제하지 않는다")
        void shouldNotDeleteWhenAllCpIdsAreNull() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-none",
                    "맛있는 식당",
                    "서울 강남구",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    null,
                    null,
                    null
            );

            // when
            cpIdIndexRepository.deleteIndex(markerInfo);

            // then
            verify(hashOperations, never()).delete(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("clearAll()")
    class ClearAllTest {

        @Test
        @DisplayName("인덱스 키 전체를 삭제한다")
        void shouldDeleteEntireIndexKey() {
            // when
            cpIdIndexRepository.clearAll();

            // then
            verify(redisTemplate).delete(CP_INDEX_KEY);
        }
    }
}
