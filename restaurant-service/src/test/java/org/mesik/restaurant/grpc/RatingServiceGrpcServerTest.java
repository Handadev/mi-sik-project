package org.mesik.restaurant.grpc;

import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mesik.restaurant.service.RestaurantService;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingServiceGrpcServer 테스트")
class RatingServiceGrpcServerTest {

    @Mock
    private RestaurantService restaurantService;

    @Mock
    private StreamObserver<UpdateRatingResponse> responseObserver;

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

        // when
        grpcServer.updateRestaurantRating(request, responseObserver);

        // then
        ArgumentCaptor<UpdateRatingResponse> responseCaptor = ArgumentCaptor.forClass(UpdateRatingResponse.class);
        verify(responseObserver).onNext(responseCaptor.capture());
        verify(responseObserver).onCompleted();

        UpdateRatingResponse response = responseCaptor.getValue();
        assertThat(response.getSuccess()).isTrue();
        assertThat(response.getErrorMessage()).isEmpty();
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

        // when
        grpcServer.updateRestaurantRating(request, responseObserver);

        // then
        ArgumentCaptor<UpdateRatingResponse> responseCaptor = ArgumentCaptor.forClass(UpdateRatingResponse.class);
        verify(responseObserver).onNext(responseCaptor.capture());
        verify(responseObserver).onCompleted();

        UpdateRatingResponse response = responseCaptor.getValue();
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getErrorMessage()).isEqualTo("Restaurant not found");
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

        // when
        grpcServer.updateRestaurantRating(request, responseObserver);

        // then
        ArgumentCaptor<UpdateRatingResponse> responseCaptor = ArgumentCaptor.forClass(UpdateRatingResponse.class);
        verify(responseObserver).onNext(responseCaptor.capture());
        verify(responseObserver).onCompleted();

        UpdateRatingResponse response = responseCaptor.getValue();
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getErrorMessage()).contains("0.0에서 5.0 사이");
    }
}
