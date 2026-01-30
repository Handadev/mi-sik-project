package org.mesik.restaurant.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mesik.restaurant.service.RestaurantService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingServiceGrpcServer 테스트")
class RatingServiceGrpcServerTest {

    @Mock
    private RestaurantService restaurantService;

    private RatingServiceGrpcServer grpcServer;

    @BeforeEach
    void setUp() {
        grpcServer = new RatingServiceGrpcServer(restaurantService);
    }

    @Test
    @DisplayName("gRPC 요청 성공 처리")
    void shouldHandleSuccessfulRequest() {
        // given
        UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                .setRestaurantId("restaurant-123")
                .setAverageRating(4.5)
                .setReviewCount(100)
                .setTriggeredBy("REVIEW_CREATED")
                .build();

        when(restaurantService.updateRestaurantRating("restaurant-123", 4.5, 100))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(grpcServer.updateRestaurantRating(Mono.just(request)))
                .assertNext(response -> {
                    assertThat(response.getSuccess()).isTrue();
                    assertThat(response.getErrorMessage()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑 미존재 시 실패 응답")
    void shouldReturnFailureWhenRestaurantNotFound() {
        // given
        UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                .setRestaurantId("non-existent-id")
                .setAverageRating(4.0)
                .setReviewCount(50)
                .setTriggeredBy("REVIEW_UPDATED")
                .build();

        when(restaurantService.updateRestaurantRating("non-existent-id", 4.0, 50))
                .thenReturn(Mono.just(false));

        // when & then
        StepVerifier.create(grpcServer.updateRestaurantRating(Mono.just(request)))
                .assertNext(response -> {
                    assertThat(response.getSuccess()).isFalse();
                    assertThat(response.getErrorMessage()).isEqualTo("Restaurant not found");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("서비스 예외 시 에러 응답")
    void shouldReturnErrorWhenServiceThrows() {
        // given
        UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                .setRestaurantId("restaurant-123")
                .setAverageRating(6.0)  // Invalid rating
                .setReviewCount(10)
                .setTriggeredBy("REVIEW_CREATED")
                .build();

        when(restaurantService.updateRestaurantRating(anyString(), anyDouble(), anyLong()))
                .thenReturn(Mono.error(new IllegalArgumentException("평점은 0.0에서 5.0 사이여야 합니다")));

        // when & then
        StepVerifier.create(grpcServer.updateRestaurantRating(Mono.just(request)))
                .assertNext(response -> {
                    assertThat(response.getSuccess()).isFalse();
                    assertThat(response.getErrorMessage()).contains("0.0에서 5.0 사이");
                })
                .verifyComplete();
    }
}
