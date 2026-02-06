package org.mesik.adminstatisticsagent.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartSpec;
import org.mesik.adminstatisticsagent.dto.tool.*;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.mesik.adminstatisticsagent.service.*;
import org.mesik.adminstatisticsagent.tool.*;
import org.mesik.common.grpc.DateCount;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.mesik.restaurant.grpc.*;
import org.mesik.review.grpc.OverallReviewStatsResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * AI 통계 전체 플로우 통합 테스트
 * ToolExecutor → ChartSpecConverter 플로우 검증 (gRPC Mock)
 */
@ExtendWith(MockitoExtension.class)
class AiStatsIntegrationTest {

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    @Mock
    private UserGrpcClient userGrpcClient;

    private ToolExecutor toolExecutor;
    private ChartSpecConverter chartSpecConverter;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        RestaurantRankingTool restaurantRankingTool = new RestaurantRankingTool(restaurantGrpcClient, reviewGrpcClient);
        ReviewStatsTool reviewStatsTool = new ReviewStatsTool(reviewGrpcClient, restaurantGrpcClient);
        TimeSeriesDataTool timeSeriesDataTool = new TimeSeriesDataTool(userGrpcClient, reviewGrpcClient, restaurantGrpcClient);
        CategoryDistributionTool categoryDistributionTool = new CategoryDistributionTool(restaurantGrpcClient);

        List<StatisticsTool> tools = List.of(
                restaurantRankingTool,
                reviewStatsTool,
                timeSeriesDataTool,
                categoryDistributionTool
        );

        ToolRegistry toolRegistry = new ToolRegistry(tools);
        toolExecutor = new ToolExecutor(toolRegistry, objectMapper);
        chartSpecConverter = new ChartSpecConverter();
    }

    @Test
    @DisplayName("음식점 순위 Tool 실행 및 ChartSpec 변환 테스트")
    void shouldExecuteRestaurantRankingToolAndConvertToChartSpec() {
        // given
        when(restaurantGrpcClient.getTopRestaurants(anyInt(), anyString(), any(), any()))
                .thenReturn(Mono.just(TopRestaurantsResponse.newBuilder()
                        .addRestaurants(RankedRestaurant.newBuilder()
                                .setRank(1).setRestaurantId("r1").setName("맛집1")
                                .setMainCategory("한식").setProvince("서울")
                                .setAverageRating(4.5).setReviewCount(100)
                                .build())
                        .setSortCriteria("REVIEW_COUNT")
                        .setTotalCount(1)
                        .build()));

        String toolName = "getRestaurantRanking";
        String inputJson = "{\"limit\": 10, \"criteria\": \"reviewCount\"}";

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(RestaurantRankingResult.class);

                    RestaurantRankingResult rankingResult = (RestaurantRankingResult) toolResult.result();
                    assertThat(rankingResult.getRestaurants()).isNotEmpty();

                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, rankingResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("bar");
                    assertThat(chartSpec.getTitle()).contains("음식점 순위");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("카테고리 분포 Tool 실행 및 Doughnut 차트 변환 테스트")
    void shouldExecuteCategoryDistributionToolAndConvertToDoughnutChart() {
        // given
        when(restaurantGrpcClient.getRestaurantStatsByGroup("CATEGORY"))
                .thenReturn(Mono.just(StatsGroupResponse.newBuilder()
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("한식").setRestaurantCount(100)
                                .setTotalReviewCount(500).setAverageRating(4.3).build())
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("중식").setRestaurantCount(80)
                                .setTotalReviewCount(300).setAverageRating(4.1).build())
                        .setTotalRestaurantCount(180)
                        .build()));

        String toolName = "getCategoryDistribution";
        String inputJson = "{\"type\": \"foodCategory\"}";

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(toolResult -> {
                    assertThat(toolResult.result()).isInstanceOf(CategoryDistResult.class);

                    CategoryDistResult distResult = (CategoryDistResult) toolResult.result();
                    assertThat(distResult.getCategories()).isNotEmpty();

                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, distResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("doughnut");
                    assertThat(chartSpec.getTitle()).contains("분포");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("시계열 데이터 Tool 실행 및 Line 차트 변환 테스트")
    void shouldExecuteTimeSeriesToolAndConvertToLineChart() {
        // given
        when(userGrpcClient.getUserCountByDateRange(anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(DateRangeCountResponse.newBuilder()
                        .addCounts(DateCount.newBuilder().setDate("2026-01-01").setCount(10).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01-02").setCount(15).build())
                        .setTotalCount(25)
                        .build()));

        String toolName = "getTimeSeriesData";
        String inputJson = "{\"metric\": \"newUsers\", \"period\": \"month\"}";

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(toolResult -> {
                    assertThat(toolResult.result()).isInstanceOf(TimeSeriesResult.class);

                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) toolResult.result();
                    assertThat(timeSeriesResult.getDataPoints()).isNotEmpty();

                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, timeSeriesResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("line");
                    assertThat(chartSpec.getTitle()).contains("추이");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("리뷰 통계 Tool (rating groupBy) 실행 및 Bar 차트 변환 테스트")
    void shouldExecuteReviewStatsToolAndConvertToBarChart() {
        // given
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

        String toolName = "getReviewStats";
        String inputJson = "{\"groupBy\": \"rating\"}";

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(toolResult -> {
                    assertThat(toolResult.result()).isInstanceOf(ReviewStatsResult.class);

                    ReviewStatsResult reviewResult = (ReviewStatsResult) toolResult.result();
                    assertThat(reviewResult.getTotalReviews()).isEqualTo(5000);
                    assertThat(reviewResult.getRatingDistribution()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 Tool 실행 시 에러 발생")
    void shouldThrowErrorForUnknownTool() {
        StepVerifier.create(toolExecutor.execute("unknownTool", "{}"))
                .expectError()
                .verify();
    }

    @Test
    @DisplayName("모든 Tool이 등록되어 있는지 확인")
    void shouldHaveAllToolsRegistered() {
        List<String> expectedTools = List.of(
                "getRestaurantRanking",
                "getReviewStats",
                "getTimeSeriesData",
                "getCategoryDistribution"
        );

        // gRPC mock 설정
        when(restaurantGrpcClient.getTopRestaurants(anyInt(), anyString(), any(), any()))
                .thenReturn(Mono.just(TopRestaurantsResponse.newBuilder().build()));
        when(restaurantGrpcClient.getRestaurantStatsByGroup(anyString()))
                .thenReturn(Mono.just(StatsGroupResponse.newBuilder().build()));
        when(userGrpcClient.getUserCountByDateRange(anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(DateRangeCountResponse.newBuilder().build()));

        for (String toolName : expectedTools) {
            String inputJson = toolName.equals("getTimeSeriesData")
                    ? "{\"metric\": \"newUsers\"}"
                    : "{}";
            StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                    .assertNext(result -> assertThat(result.toolName()).isEqualTo(toolName))
                    .verifyComplete();
        }
    }
}
