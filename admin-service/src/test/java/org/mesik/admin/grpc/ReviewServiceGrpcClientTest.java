package org.mesik.admin.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceGrpcClientTest {

    @Mock
    private ReactorReviewServiceGrpc.ReactorReviewServiceStub reactorStub;

    private ReviewServiceGrpcClient grpcClient;

    @BeforeEach
    void setUp() {
        grpcClient = new ReviewServiceGrpcClient(reactorStub);
    }

    @Nested
    @DisplayName("getReviewStatsByRestaurant")
    class GetReviewStatsByRestaurantTest {

        @Test
        @DisplayName("레스토랑별 리뷰 통계 조회 성공")
        void shouldGetReviewStatsByRestaurantSuccessfully() {
            // given
            String restaurantId = "rest-123";
            ReviewStatsResponse expectedResponse = ReviewStatsResponse.newBuilder()
                    .setRestaurantId(restaurantId)
                    .setTotalCount(100)
                    .setAverageRating(4.2)
                    .setRating5Count(40)
                    .setRating4Count(30)
                    .setRating3Count(20)
                    .setRating2Count(7)
                    .setRating1Count(3)
                    .build();

            when(reactorStub.getReviewStatsByRestaurant(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getReviewStatsByRestaurant(restaurantId))
                    .expectNextMatches(response ->
                            response.getRestaurantId().equals(restaurantId) &&
                            response.getTotalCount() == 100 &&
                            response.getAverageRating() == 4.2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("gRPC 서버 불가용 시 에러")
        void shouldHandleUnavailableError() {
            // given
            String restaurantId = "rest-123";
            when(reactorStub.getReviewStatsByRestaurant(any(Mono.class)))
                    .thenReturn(Mono.error(new StatusRuntimeException(Status.UNAVAILABLE)));

            // when & then
            StepVerifier.create(grpcClient.getReviewStatsByRestaurant(restaurantId))
                    .expectError(StatusRuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("getReviewCountByUser")
    class GetReviewCountByUserTest {

        @Test
        @DisplayName("사용자별 리뷰 수 조회 성공")
        void shouldGetReviewCountByUserSuccessfully() {
            // given
            long userId = 1L;
            ReviewCountResponse expectedResponse = ReviewCountResponse.newBuilder()
                    .setCount(25)
                    .build();

            when(reactorStub.getReviewCountByUser(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getReviewCountByUser(userId))
                    .expectNext(25L)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getReviewCountByRestaurant")
    class GetReviewCountByRestaurantTest {

        @Test
        @DisplayName("레스토랑별 리뷰 수 조회 성공")
        void shouldGetReviewCountByRestaurantSuccessfully() {
            // given
            String restaurantId = "rest-123";
            ReviewCountResponse expectedResponse = ReviewCountResponse.newBuilder()
                    .setCount(150)
                    .build();

            when(reactorStub.getReviewCountByRestaurant(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getReviewCountByRestaurant(restaurantId))
                    .expectNext(150L)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getRecentReviews")
    class GetRecentReviewsTest {

        @Test
        @DisplayName("최근 리뷰 목록 조회 성공")
        void shouldGetRecentReviewsSuccessfully() {
            // given
            int limit = 10;
            RecentReviewsResponse expectedResponse = RecentReviewsResponse.newBuilder()
                    .addReviews(ReviewSummary.newBuilder()
                            .setId(1L)
                            .setUserId(100L)
                            .setRestaurantId("rest-1")
                            .setRating(5)
                            .setContentPreview("맛있어요!")
                            .build())
                    .addReviews(ReviewSummary.newBuilder()
                            .setId(2L)
                            .setUserId(101L)
                            .setRestaurantId("rest-2")
                            .setRating(4)
                            .setContentPreview("괜찮아요")
                            .build())
                    .build();

            when(reactorStub.getRecentReviews(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRecentReviews(limit))
                    .expectNextMatches(response ->
                            response.getReviewsCount() == 2 &&
                            response.getReviews(0).getRating() == 5)
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 결과 반환")
        void shouldReturnEmptyResult() {
            // given
            int limit = 10;
            RecentReviewsResponse expectedResponse = RecentReviewsResponse.newBuilder().build();

            when(reactorStub.getRecentReviews(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRecentReviews(limit))
                    .expectNextMatches(response -> response.getReviewsCount() == 0)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getReportStats")
    class GetReportStatsTest {

        @Test
        @DisplayName("신고 통계 조회 성공")
        void shouldGetReportStatsSuccessfully() {
            // given
            ReportStatsResponse expectedResponse = ReportStatsResponse.newBuilder()
                    .setPendingCount(15)
                    .setResolvedCount(80)
                    .setDismissedCount(5)
                    .setTotalCount(100)
                    .build();

            when(reactorStub.getReportStats(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getReportStats())
                    .expectNextMatches(response ->
                            response.getPendingCount() == 15 &&
                            response.getResolvedCount() == 80 &&
                            response.getTotalCount() == 100)
                    .verifyComplete();
        }
    }
}
