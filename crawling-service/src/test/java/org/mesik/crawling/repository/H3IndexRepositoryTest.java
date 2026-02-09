package org.mesik.crawling.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;

import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("H3IndexRepository 단위 테스트")
class H3IndexRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private SetOperations<String, String> setOperations;
    private H3IndexRepositoryImpl h3IndexRepository;

    private static final String H3_KEY_PREFIX = "restaurant:h3:";

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        setOperations = mock(SetOperations.class);
        doReturn(setOperations).when(redisTemplate).opsForSet();

        h3IndexRepository = new H3IndexRepositoryImpl(redisTemplate);
    }

    @Nested
    @DisplayName("addToSet()")
    class AddToSetTest {

        @Test
        @DisplayName("H3 SET에 레스토랑 ID를 추가한다")
        void shouldAddRestaurantIdToH3Set() {
            // given
            int resolution = 8;
            String h3Index = "882830829ffffff";
            String restaurantId = "restaurant-123";

            // when
            h3IndexRepository.addToSet(resolution, h3Index, restaurantId, "");

            // then
            verify(setOperations).add(eq(H3_KEY_PREFIX + "8:882830829ffffff"), eq(restaurantId));
        }

        @Test
        @DisplayName(":new 접미사로 H3 SET에 추가할 수 있다")
        void shouldAddWithNewSuffix() {
            // given
            int resolution = 7;
            String h3Index = "872830829ffffff";
            String restaurantId = "restaurant-456";

            // when
            h3IndexRepository.addToSet(resolution, h3Index, restaurantId, ":new");

            // then
            verify(setOperations).add(eq(H3_KEY_PREFIX + "7:872830829ffffff:new"), eq(restaurantId));
        }
    }

    @Nested
    @DisplayName("getMembers()")
    class GetMembersTest {

        @Test
        @DisplayName("H3 SET의 모든 멤버를 반환한다")
        void shouldReturnAllMembers() {
            // given
            int resolution = 8;
            String h3Index = "882830829ffffff";
            Set<String> expected = Set.of("restaurant-1", "restaurant-2");
            when(setOperations.members(H3_KEY_PREFIX + "8:882830829ffffff")).thenReturn(expected);

            // when
            Set<String> result = h3IndexRepository.getMembers(resolution, h3Index);

            // then
            assertThat(result).containsExactlyInAnyOrder("restaurant-1", "restaurant-2");
        }

        @Test
        @DisplayName("비어있는 SET은 빈 집합을 반환한다")
        void shouldReturnEmptySetWhenNoMembers() {
            // given
            int resolution = 8;
            String h3Index = "882830829ffffff";
            when(setOperations.members(H3_KEY_PREFIX + "8:882830829ffffff")).thenReturn(null);

            // when
            Set<String> result = h3IndexRepository.getMembers(resolution, h3Index);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("finalizeSync()")
    class FinalizeSyncTest {

        @Test
        @DisplayName(":new 키를 본키로 RENAME한다")
        void shouldRenameNewKeysToLiveKeys() {
            // given
            Set<String> newKeys = Set.of(
                    "restaurant:h3:8:882830829ffffff:new",
                    "restaurant:h3:7:872830829ffffff:new"
            );
            when(redisTemplate.keys(H3_KEY_PREFIX + "*:new")).thenReturn(newKeys);

            // 기존 본키
            Set<String> currentKeys = Set.of(
                    "restaurant:h3:8:882830829ffffff",
                    "restaurant:h3:7:872830829ffffff",
                    "restaurant:h3:8:882830830ffffff" // 고아 키 (new에 없음)
            );
            when(redisTemplate.keys(H3_KEY_PREFIX + "*")).thenReturn(currentKeys);

            // when
            h3IndexRepository.finalizeSync();

            // then
            // RENAME 호출 확인
            verify(redisTemplate).rename("restaurant:h3:8:882830829ffffff:new", "restaurant:h3:8:882830829ffffff");
            verify(redisTemplate).rename("restaurant:h3:7:872830829ffffff:new", "restaurant:h3:7:872830829ffffff");

            // 고아 키 삭제 확인
            verify(redisTemplate).delete("restaurant:h3:8:882830830ffffff");
        }

        @Test
        @DisplayName(":new 키가 없으면 아무것도 하지 않는다")
        void shouldDoNothingWhenNoNewKeys() {
            // given
            when(redisTemplate.keys(H3_KEY_PREFIX + "*:new")).thenReturn(Collections.emptySet());

            // when
            h3IndexRepository.finalizeSync();

            // then
            verify(redisTemplate, never()).rename(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("findAllNewKeys()")
    class FindAllNewKeysTest {

        @Test
        @DisplayName(":new 접미사 키 목록을 반환한다")
        void shouldReturnNewKeys() {
            // given
            Set<String> expected = Set.of("restaurant:h3:8:abc:new");
            when(redisTemplate.keys(H3_KEY_PREFIX + "*:new")).thenReturn(expected);

            // when
            Set<String> result = h3IndexRepository.findAllNewKeys();

            // then
            assertThat(result).isEqualTo(expected);
        }
    }
}
