package org.mesik.restaurant.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.repository.RestaurantCustomRepository;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantService 테스트")
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantCustomRepository restaurantCustomRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    @Test
    @DisplayName("평점 업데이트 성공")
    void shouldUpdateRatingSuccessfully() {
        // given
        String restaurantId = "test-restaurant-id";
        double avgRating = 4.5;
        long reviewCount = 100;

        when(restaurantRepository.existsById(restaurantId)).thenReturn(Mono.just(true));
        when(restaurantCustomRepository.updateRating(eq(restaurantId), eq(avgRating), eq(reviewCount)))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, avgRating, reviewCount))
                .expectNext(true)
                .verifyComplete();

        verify(restaurantRepository).existsById(restaurantId);
        verify(restaurantCustomRepository).updateRating(restaurantId, avgRating, reviewCount);
    }

    @Test
    @DisplayName("존재하지 않는 레스토랑 업데이트 시 false 반환")
    void shouldReturnFalseWhenRestaurantNotFound() {
        // given
        String restaurantId = "non-existent-id";
        double avgRating = 4.0;
        long reviewCount = 50;

        when(restaurantRepository.existsById(restaurantId)).thenReturn(Mono.just(false));

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, avgRating, reviewCount))
                .expectNext(false)
                .verifyComplete();

        verify(restaurantRepository).existsById(restaurantId);
        verify(restaurantCustomRepository, never()).updateRating(eq(restaurantId), anyDouble(), anyLong());
    }

    @Test
    @DisplayName("평점이 0 미만일 경우 오류 발생")
    void shouldThrowErrorWhenRatingBelowZero() {
        // given
        String restaurantId = "test-restaurant-id";
        double invalidRating = -0.1;
        long reviewCount = 10;

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, invalidRating, reviewCount))
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                        throwable.getMessage().contains("0.0에서 5.0 사이"))
                .verify();
    }

    @Test
    @DisplayName("평점이 5 초과일 경우 오류 발생")
    void shouldThrowErrorWhenRatingAboveFive() {
        // given
        String restaurantId = "test-restaurant-id";
        double invalidRating = 5.1;
        long reviewCount = 10;

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, invalidRating, reviewCount))
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                        throwable.getMessage().contains("0.0에서 5.0 사이"))
                .verify();
    }

    @Test
    @DisplayName("경계값 테스트 - 평점 0.0 허용")
    void shouldAllowRatingZero() {
        // given
        String restaurantId = "test-restaurant-id";
        double avgRating = 0.0;
        long reviewCount = 0;

        when(restaurantRepository.existsById(restaurantId)).thenReturn(Mono.just(true));
        when(restaurantCustomRepository.updateRating(eq(restaurantId), eq(avgRating), eq(reviewCount)))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, avgRating, reviewCount))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("경계값 테스트 - 평점 5.0 허용")
    void shouldAllowRatingFive() {
        // given
        String restaurantId = "test-restaurant-id";
        double avgRating = 5.0;
        long reviewCount = 1000;

        when(restaurantRepository.existsById(restaurantId)).thenReturn(Mono.just(true));
        when(restaurantCustomRepository.updateRating(eq(restaurantId), eq(avgRating), eq(reviewCount)))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(restaurantService.updateRestaurantRating(restaurantId, avgRating, reviewCount))
                .expectNext(true)
                .verifyComplete();
    }
}
