package org.mesik.adminstatisticsagent.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartSpec;
import org.mesik.adminstatisticsagent.dto.tool.*;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.mesik.adminstatisticsagent.service.*;
import org.mesik.adminstatisticsagent.tool.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AI 통계 전체 플로우 통합 테스트
 * ToolExecutor → ChartSpecConverter 플로우 검증 (Claude API Mock)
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

        // Tool 생성 및 등록 (Tool은 Mock 데이터 반환)
        RestaurantRankingTool restaurantRankingTool = new RestaurantRankingTool(restaurantGrpcClient, reviewGrpcClient);
        ReviewStatsTool reviewStatsTool = new ReviewStatsTool(reviewGrpcClient);
        TimeSeriesDataTool timeSeriesDataTool = new TimeSeriesDataTool();
        CategoryDistributionTool categoryDistributionTool = new CategoryDistributionTool(restaurantGrpcClient);
        SearchKeywordTrendsTool searchKeywordTrendsTool = new SearchKeywordTrendsTool();
        UserActivityStatsTool userActivityStatsTool = new UserActivityStatsTool(userGrpcClient);

        List<StatisticsTool> tools = List.of(
                restaurantRankingTool,
                reviewStatsTool,
                timeSeriesDataTool,
                categoryDistributionTool,
                searchKeywordTrendsTool,
                userActivityStatsTool
        );

        ToolRegistry toolRegistry = new ToolRegistry(tools);
        toolExecutor = new ToolExecutor(toolRegistry, objectMapper);
        chartSpecConverter = new ChartSpecConverter();
    }

    @Test
    @DisplayName("음식점 순위 Tool 실행 및 ChartSpec 변환 테스트")
    void shouldExecuteRestaurantRankingToolAndConvertToChartSpec() {
        // given
        String toolName = "getRestaurantRanking";
        String inputJson = "{\"limit\": 10, \"criteria\": \"reviewCount\"}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(RestaurantRankingResult.class);

                    RestaurantRankingResult rankingResult = (RestaurantRankingResult) toolResult.result();
                    assertThat(rankingResult.getRestaurants()).isNotEmpty();
                    assertThat(rankingResult.getRankingCriteria()).isEqualTo("reviewCount");

                    // ChartSpec 변환 테스트
                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, rankingResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("bar");
                    assertThat(chartSpec.getTitle()).contains("음식점 순위");
                    assertThat(chartSpec.getData().getLabels()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("카테고리 분포 Tool 실행 및 Doughnut 차트 변환 테스트")
    void shouldExecuteCategoryDistributionToolAndConvertToDoughnutChart() {
        // given
        String toolName = "getCategoryDistribution";
        String inputJson = "{\"type\": \"foodCategory\"}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(CategoryDistResult.class);

                    CategoryDistResult distResult = (CategoryDistResult) toolResult.result();
                    assertThat(distResult.getCategories()).isNotEmpty();

                    // ChartSpec 변환 테스트 - 분포는 doughnut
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
        String toolName = "getTimeSeriesData";
        String inputJson = "{\"metric\": \"newUsers\", \"period\": \"6months\"}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(TimeSeriesResult.class);

                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) toolResult.result();
                    assertThat(timeSeriesResult.getDataPoints()).isNotEmpty();

                    // ChartSpec 변환 테스트 - 시계열은 line
                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, timeSeriesResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("line");
                    assertThat(chartSpec.getTitle()).contains("추이");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자 활동 통계 Tool 실행 및 Radar 차트 변환 테스트")
    void shouldExecuteUserActivityToolAndConvertToRadarChart() {
        // given
        String toolName = "getUserActivityStats";
        String inputJson = "{\"type\": \"weekly\"}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(UserActivityResult.class);

                    UserActivityResult activityResult = (UserActivityResult) toolResult.result();
                    assertThat(activityResult.getWeeklyPattern()).isNotEmpty();

                    // ChartSpec 변환 테스트 - 요일별 활동은 radar
                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, activityResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("radar");
                    assertThat(chartSpec.getTitle()).contains("요일별");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("리뷰 통계 Tool 실행 및 Bar 차트 변환 테스트")
    void shouldExecuteReviewStatsToolAndConvertToBarChart() {
        // given
        String toolName = "getReviewStats";
        String inputJson = "{}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(ReviewStatsResult.class);

                    ReviewStatsResult reviewResult = (ReviewStatsResult) toolResult.result();
                    assertThat(reviewResult.getCategoryStats()).isNotEmpty();

                    // ChartSpec 변환 테스트 - 리뷰 통계는 bar
                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, reviewResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("bar");
                    assertThat(chartSpec.getTitle()).contains("리뷰");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("검색어 트렌드 Tool 실행 및 Bar 차트 변환 테스트")
    void shouldExecuteSearchTrendsToolAndConvertToBarChart() {
        // given
        String toolName = "getSearchKeywordTrends";
        String inputJson = "{\"limit\": 10}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isInstanceOf(SearchTrendsResult.class);

                    SearchTrendsResult trendsResult = (SearchTrendsResult) toolResult.result();
                    assertThat(trendsResult.getKeywords()).isNotEmpty();

                    // ChartSpec 변환 테스트 - 검색 트렌드는 bar
                    ChartSpec chartSpec = chartSpecConverter.convert(toolName, trendsResult);
                    assertThat(chartSpec).isNotNull();
                    assertThat(chartSpec.getChartType()).isEqualTo("bar");
                    assertThat(chartSpec.getTitle()).contains("검색어");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 Tool 실행 시 에러 발생")
    void shouldThrowErrorForUnknownTool() {
        // given
        String toolName = "unknownTool";
        String inputJson = "{}";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, inputJson);

        // then
        StepVerifier.create(result)
                .expectError()
                .verify();
    }

    @Test
    @DisplayName("잘못된 JSON 입력 시에도 정상 처리")
    void shouldHandleInvalidJsonInput() {
        // given
        String toolName = "getRestaurantRanking";
        String invalidJson = "invalid json";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, invalidJson);

        // then - 잘못된 JSON은 빈 Map으로 처리되어 기본값 사용
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isNotNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("null 입력 시에도 정상 처리")
    void shouldHandleNullInput() {
        // given
        String toolName = "getRestaurantRanking";

        // when
        Mono<ToolExecutor.ToolExecutionResult> result = toolExecutor.execute(toolName, null);

        // then - null은 빈 Map으로 처리
        StepVerifier.create(result)
                .assertNext(toolResult -> {
                    assertThat(toolResult.toolName()).isEqualTo(toolName);
                    assertThat(toolResult.result()).isNotNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("모든 Tool이 등록되어 있는지 확인")
    void shouldHaveAllToolsRegistered() {
        // when & then
        List<String> expectedTools = List.of(
                "getRestaurantRanking",
                "getReviewStats",
                "getTimeSeriesData",
                "getCategoryDistribution",
                "getSearchKeywordTrends",
                "getUserActivityStats"
        );

        for (String toolName : expectedTools) {
            StepVerifier.create(toolExecutor.execute(toolName, "{}"))
                    .assertNext(result -> assertThat(result.toolName()).isEqualTo(toolName))
                    .verifyComplete();
        }
    }
}
