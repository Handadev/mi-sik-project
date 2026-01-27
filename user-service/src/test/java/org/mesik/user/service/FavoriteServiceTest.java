package org.mesik.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.domain.entity.Favorite;
import org.mesik.user.dto.response.FavoriteDTO;
import org.mesik.user.dto.response.FavoriteListResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.FavoriteRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FavoriteService 테스트")
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private static final Long USER_ID = 1L;
    private static final String RESTAURANT_ID = "restaurant-001";

    @Nested
    @DisplayName("즐겨찾기 추가 테스트")
    class AddFavoriteTest {

        @Test
        @DisplayName("새로운 즐겨찾기를 추가한다")
        void should_add_new_favorite() {
            // given
            when(favoriteRepository.existsByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.just(false));
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(0L));
            when(favoriteRepository.save(any(Favorite.class)))
                    .thenReturn(Mono.just(createFavorite(1L, USER_ID, RESTAURANT_ID)));

            // when & then
            StepVerifier.create(favoriteService.addFavorite(USER_ID, RESTAURANT_ID))
                    .verifyComplete();

            verify(favoriteRepository).save(any(Favorite.class));
        }

        @Test
        @DisplayName("이미 즐겨찾기된 식당이면 무시한다 (멱등성)")
        void should_ignore_when_already_favorite() {
            // given
            when(favoriteRepository.existsByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(favoriteService.addFavorite(USER_ID, RESTAURANT_ID))
                    .verifyComplete();

            verify(favoriteRepository, never()).save(any(Favorite.class));
        }

        @Test
        @DisplayName("즐겨찾기가 100개 이상이면 예외 발생")
        void should_throw_exception_when_favorite_limit_exceeded() {
            // given
            when(favoriteRepository.existsByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.just(false));
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(100L));

            // when & then
            StepVerifier.create(favoriteService.addFavorite(USER_ID, RESTAURANT_ID))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.FAVORITE_LIMIT_EXCEEDED)
                    .verify();

            verify(favoriteRepository, never()).save(any(Favorite.class));
        }
    }

    @Nested
    @DisplayName("즐겨찾기 삭제 테스트")
    class RemoveFavoriteTest {

        @Test
        @DisplayName("즐겨찾기를 삭제한다")
        void should_remove_favorite() {
            // given
            when(favoriteRepository.deleteByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(favoriteService.removeFavorite(USER_ID, RESTAURANT_ID))
                    .verifyComplete();

            verify(favoriteRepository).deleteByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID);
        }

        @Test
        @DisplayName("존재하지 않는 즐겨찾기 삭제해도 에러 없이 완료 (멱등성)")
        void should_complete_when_favorite_not_exists() {
            // given
            when(favoriteRepository.deleteByUserIdAndRestaurantId(USER_ID, "not-exists"))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(favoriteService.removeFavorite(USER_ID, "not-exists"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("즐겨찾기 목록 조회 테스트")
    class GetFavoritesTest {

        @Test
        @DisplayName("즐겨찾기 목록을 페이지네이션으로 조회한다")
        void should_get_favorites_with_pagination() {
            // given
            int page = 0;
            int size = 10;
            Favorite favorite1 = createFavorite(1L, USER_ID, "restaurant-001");
            Favorite favorite2 = createFavorite(2L, USER_ID, "restaurant-002");

            when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(eq(USER_ID), any(PageRequest.class)))
                    .thenReturn(Flux.just(favorite1, favorite2));
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(favoriteService.getFavorites(USER_ID, page, size))
                    .assertNext(response -> {
                        assertThat(response.getFavorites()).hasSize(2);
                        assertThat(response.getPage()).isEqualTo(page);
                        assertThat(response.getSize()).isEqualTo(size);
                        assertThat(response.getTotalCount()).isEqualTo(2L);
                        assertThat(response.getTotalPages()).isEqualTo(1);
                        assertThat(response.isHasNext()).isFalse();
                        assertThat(response.isHasPrevious()).isFalse();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 즐겨찾기 목록을 조회한다")
        void should_return_empty_list_when_no_favorites() {
            // given
            when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(eq(USER_ID), any(PageRequest.class)))
                    .thenReturn(Flux.empty());
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(0L));

            // when & then
            StepVerifier.create(favoriteService.getFavorites(USER_ID, 0, 10))
                    .assertNext(response -> {
                        assertThat(response.getFavorites()).isEmpty();
                        assertThat(response.getTotalCount()).isEqualTo(0L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("두 번째 페이지 조회 시 hasPrevious가 true")
        void should_have_previous_when_page_greater_than_zero() {
            // given
            int page = 1;
            int size = 10;
            Favorite favorite = createFavorite(11L, USER_ID, "restaurant-011");

            when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(eq(USER_ID), any(PageRequest.class)))
                    .thenReturn(Flux.just(favorite));
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(15L));

            // when & then
            StepVerifier.create(favoriteService.getFavorites(USER_ID, page, size))
                    .assertNext(response -> {
                        assertThat(response.isHasPrevious()).isTrue();
                        assertThat(response.isHasNext()).isFalse();
                        assertThat(response.getTotalPages()).isEqualTo(2);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("즐겨찾기 여부 확인 테스트")
    class IsFavoriteTest {

        @Test
        @DisplayName("즐겨찾기한 식당이면 true 반환")
        void should_return_true_when_favorite() {
            // given
            when(favoriteRepository.existsByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(favoriteService.isFavorite(USER_ID, RESTAURANT_ID))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("즐겨찾기하지 않은 식당이면 false 반환")
        void should_return_false_when_not_favorite() {
            // given
            when(favoriteRepository.existsByUserIdAndRestaurantId(USER_ID, RESTAURANT_ID))
                    .thenReturn(Mono.just(false));

            // when & then
            StepVerifier.create(favoriteService.isFavorite(USER_ID, RESTAURANT_ID))
                    .expectNext(false)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("즐겨찾기 개수 조회 테스트")
    class GetFavoriteCountTest {

        @Test
        @DisplayName("사용자의 즐겨찾기 개수를 조회한다")
        void should_return_favorite_count() {
            // given
            when(favoriteRepository.countByUserId(USER_ID))
                    .thenReturn(Mono.just(5L));

            // when & then
            StepVerifier.create(favoriteService.getFavoriteCount(USER_ID))
                    .expectNext(5L)
                    .verifyComplete();
        }
    }

    private Favorite createFavorite(Long id, Long userId, String restaurantId) {
        return Favorite.builder()
                .id(id)
                .userId(userId)
                .restaurantId(restaurantId)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
