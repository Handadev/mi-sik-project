package org.mesik.adminstatisticsagent.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewGrpcClientTest {

    @Mock
    private ReactorReviewServiceGrpc.ReactorReviewServiceStub reactorStub;

    private ReviewGrpcClient reviewGrpcClient;

    @BeforeEach
    void setUp() {
        reviewGrpcClient = new ReviewGrpcClient(reactorStub);
    }

    @Test
    @DisplayName("레스토랑별 리뷰 통계를 조회할 수 있다")
    void shouldGetReviewStatsByRestaurant() {
        // given
        String restaurantId = "rest-123";
        ReviewStatsResponse expectedResponse = ReviewStatsResponse.newBuilder()
                .setRestaurantId(restaurantId)
                .setTotalCount(100)
                .setAverageRating(4.2)
                .build();

        when(reactorStub.getReviewStatsByRestaurant(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(reviewGrpcClient.getReviewStatsByRestaurant(restaurantId))
                .assertNext(response -> {
                    assertThat(response.getRestaurantId()).isEqualTo(restaurantId);
                    assertThat(response.getTotalCount()).isEqualTo(100);
                    assertThat(response.getAverageRating()).isEqualTo(4.2);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자별 리뷰 수를 조회할 수 있다")
    void shouldGetReviewCountByUser() {
        // given
        long userId = 123L;
        ReviewCountResponse expectedResponse = ReviewCountResponse.newBuilder()
                .setCount(25)
                .build();

        when(reactorStub.getReviewCountByUser(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(reviewGrpcClient.getReviewCountByUser(userId))
                .assertNext(count -> {
                    assertThat(count).isEqualTo(25L);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑별 리뷰 수를 조회할 수 있다")
    void shouldGetReviewCountByRestaurant() {
        // given
        String restaurantId = "rest-123";
        ReviewCountResponse expectedResponse = ReviewCountResponse.newBuilder()
                .setCount(150)
                .build();

        when(reactorStub.getReviewCountByRestaurant(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(reviewGrpcClient.getReviewCountByRestaurant(restaurantId))
                .assertNext(count -> {
                    assertThat(count).isEqualTo(150L);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("최근 리뷰 목록을 조회할 수 있다")
    void shouldGetRecentReviews() {
        // given
        int limit = 10;
        RecentReviewsResponse expectedResponse = RecentReviewsResponse.newBuilder()
                .addReviews(ReviewSummary.newBuilder().setId(1L).setRating(5).build())
                .addReviews(ReviewSummary.newBuilder().setId(2L).setRating(4).build())
                .build();

        when(reactorStub.getRecentReviews(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(reviewGrpcClient.getRecentReviews(limit))
                .assertNext(response -> {
                    assertThat(response.getReviewsCount()).isEqualTo(2);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("신고 통계를 조회할 수 있다")
    void shouldGetReportStats() {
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
        StepVerifier.create(reviewGrpcClient.getReportStats())
                .assertNext(response -> {
                    assertThat(response.getPendingCount()).isEqualTo(15);
                    assertThat(response.getResolvedCount()).isEqualTo(80);
                    assertThat(response.getTotalCount()).isEqualTo(100);
                })
                .verifyComplete();
    }
}
