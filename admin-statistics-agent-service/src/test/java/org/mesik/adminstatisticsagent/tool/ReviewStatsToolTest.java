package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.ReviewStatsResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.restaurant.grpc.GroupStats;
import org.mesik.restaurant.grpc.StatsGroupResponse;
import org.mesik.review.grpc.OverallReviewStatsResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewStatsToolTest {

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    private ReviewStatsTool tool;

    @BeforeEach
    void setUp() {
        tool = new ReviewStatsTool(reviewGrpcClient, restaurantGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getReviewStats이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getReviewStats");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("리뷰");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("groupBy")).isTrue();
    }

    @Test
    @DisplayName("카테고리별 리뷰 통계를 조회할 수 있다")
    void shouldGetReviewStatsByCategory() {
        // given
        Map<String, Object> params = Map.of(
                "groupBy", "category"
        );

        when(restaurantGrpcClient.getRestaurantStatsByGroup(anyString()))
                .thenReturn(Mono.just(StatsGroupResponse.newBuilder()
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("한식").setRestaurantCount(100)
                                .setTotalReviewCount(500).setAverageRating(4.3).build())
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("중식").setRestaurantCount(80)
                                .setTotalReviewCount(300).setAverageRating(4.1).build())
                        .setTotalRestaurantCount(180)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(ReviewStatsResult.class);
                    ReviewStatsResult statsResult = (ReviewStatsResult) result;
                    assertThat(statsResult.getTotalReviews()).isEqualTo(800);
                    assertThat(statsResult.getCategoryStats()).hasSize(2);
                    assertThat(statsResult.getCategoryStats().get(0).getCategory()).isEqualTo("한식");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("평점별 리뷰 통계를 조회할 수 있다")
    void shouldGetReviewStatsByRating() {
        // given
        Map<String, Object> params = Map.of(
                "groupBy", "rating"
        );

        when(reviewGrpcClient.getOverallReviewStats())
                .thenReturn(Mono.just(OverallReviewStatsResponse.newBuilder()
                        .setTotalCount(5000)
                        .setAverageRating(4.28)
                        .setRating1Count(20)
                        .setRating2Count(80)
                        .setRating3Count(600)
                        .setRating4Count(1800)
                        .setRating5Count(2500)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    ReviewStatsResult statsResult = (ReviewStatsResult) result;
                    assertThat(statsResult.getTotalReviews()).isEqualTo(5000);
                    assertThat(statsResult.getOverallAverageRating()).isEqualTo(4.28);
                    assertThat(statsResult.getRatingDistribution()).isNotEmpty();
                    assertThat(statsResult.getRatingDistribution().get(5)).isEqualTo(2500L);
                })
                .verifyComplete();
    }
}
