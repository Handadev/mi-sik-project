package org.mesik.adminstatisticsagent.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReviewGrpcClientTest {

    @Mock
    private ReviewServiceGrpc.ReviewServiceBlockingStub blockingStub;

    @Mock
    private ReviewStatsResponse mockReviewStatsResponse;

    @Mock
    private RecentReviewsResponse mockRecentReviewsResponse;

    @Mock
    private ReportStatsResponse mockReportStatsResponse;

    private ReviewGrpcClient reviewGrpcClient;

    @BeforeEach
    void setUp() {
        reviewGrpcClient = new ReviewGrpcClient(blockingStub);
    }

    @Test
    @DisplayName("레스토랑별 리뷰 통계를 조회할 수 있다")
    void shouldGetReviewStatsByRestaurant() {
        // given
        String restaurantId = "restaurant-123";
        when(mockReviewStatsResponse.getRestaurantId()).thenReturn(restaurantId);
        when(mockReviewStatsResponse.getTotalCount()).thenReturn(50L);
        when(mockReviewStatsResponse.getAverageRating()).thenReturn(4.5);
        when(blockingStub.getReviewStatsByRestaurant(any(RestaurantReviewRequest.class)))
                .thenReturn(mockReviewStatsResponse);

        // when & then
        StepVerifier.create(reviewGrpcClient.getReviewStatsByRestaurant(restaurantId))
                .assertNext(response -> {
                    assertThat(response.getTotalCount()).isEqualTo(50L);
                    assertThat(response.getAverageRating()).isEqualTo(4.5);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("최근 리뷰 목록을 조회할 수 있다")
    void shouldGetRecentReviews() {
        // given
        when(mockRecentReviewsResponse.getReviewsCount()).thenReturn(10);
        when(blockingStub.getRecentReviews(any(RecentReviewsRequest.class)))
                .thenReturn(mockRecentReviewsResponse);

        // when & then
        StepVerifier.create(reviewGrpcClient.getRecentReviews(10))
                .assertNext(response -> {
                    assertThat(response.getReviewsCount()).isEqualTo(10);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("신고 통계를 조회할 수 있다")
    void shouldGetReportStats() {
        // given
        when(mockReportStatsResponse.getTotalCount()).thenReturn(100L);
        when(mockReportStatsResponse.getPendingCount()).thenReturn(20L);
        when(blockingStub.getReportStats(any(EmptyRequest.class)))
                .thenReturn(mockReportStatsResponse);

        // when & then
        StepVerifier.create(reviewGrpcClient.getReportStats())
                .assertNext(response -> {
                    assertThat(response.getTotalCount()).isEqualTo(100L);
                    assertThat(response.getPendingCount()).isEqualTo(20L);
                })
                .verifyComplete();
    }
}
