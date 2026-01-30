package org.mesik.review.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantRatingGrpcClient 테스트")
class RestaurantRatingGrpcClientTest {

    @Mock
    private ReactorRatingServiceGrpc.ReactorRatingServiceStub reactorStub;

    private RestaurantRatingGrpcClient grpcClient;

    @BeforeEach
    void setUp() {
        grpcClient = new RestaurantRatingGrpcClient(reactorStub);
    }

    @Test
    @DisplayName("레스토랑 평점 업데이트에 성공한다")
    void shouldUpdateRestaurantRatingSuccessfully() {
        // given
        String restaurantId = "restaurant-1";
        double avgRating = 4.5;
        long reviewCount = 10;
        String triggeredBy = "REVIEW_CREATED";

        UpdateRatingResponse response = UpdateRatingResponse.newBuilder()
                .setSuccess(true)
                .build();

        when(reactorStub.updateRestaurantRating(any(Mono.class)))
                .thenReturn(Mono.just(response));

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("gRPC 호출 실패 시 false를 반환한다")
    void shouldReturnFalseOnGrpcFailure() {
        // given
        String restaurantId = "restaurant-1";
        double avgRating = 4.5;
        long reviewCount = 10;
        String triggeredBy = "REVIEW_CREATED";

        UpdateRatingResponse response = UpdateRatingResponse.newBuilder()
                .setSuccess(false)
                .setErrorMessage("Restaurant not found")
                .build();

        when(reactorStub.updateRestaurantRating(any(Mono.class)))
                .thenReturn(Mono.just(response));

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    @DisplayName("gRPC 서버 UNAVAILABLE 시 오류가 발생한다")
    void shouldHandleUnavailableError() {
        // given
        String restaurantId = "restaurant-1";
        double avgRating = 4.5;
        long reviewCount = 10;
        String triggeredBy = "REVIEW_CREATED";

        when(reactorStub.updateRestaurantRating(any(Mono.class)))
                .thenReturn(Mono.error(new StatusRuntimeException(Status.UNAVAILABLE)));

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .expectError(StatusRuntimeException.class)
                .verify();
    }
}
