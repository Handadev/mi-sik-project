package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.TimeSeriesResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.mesik.common.grpc.DateCount;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeSeriesDataToolTest {

    @Mock
    private UserGrpcClient userGrpcClient;

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    private TimeSeriesDataTool tool;

    @BeforeEach
    void setUp() {
        tool = new TimeSeriesDataTool(userGrpcClient, reviewGrpcClient, restaurantGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getTimeSeriesData이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getTimeSeriesData");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("시계열");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("metric")).isTrue();
        assertThat(schema.get("properties").has("period")).isTrue();
    }

    @Test
    @DisplayName("신규 가입자 시계열 데이터를 조회할 수 있다")
    void shouldGetNewUsersTimeSeries() {
        // given
        Map<String, Object> params = Map.of(
                "metric", "newUsers",
                "period", "month",
                "interval", "day"
        );

        when(userGrpcClient.getUserCountByDateRange(anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(DateRangeCountResponse.newBuilder()
                        .addCounts(DateCount.newBuilder().setDate("2026-01-01").setCount(10).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01-02").setCount(15).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01-03").setCount(12).build())
                        .setTotalCount(37)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(TimeSeriesResult.class);
                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) result;
                    assertThat(timeSeriesResult.getMetric()).isEqualTo("newUsers");
                    assertThat(timeSeriesResult.getPeriod()).isEqualTo("month");
                    assertThat(timeSeriesResult.getDataPoints()).hasSize(3);
                    assertThat(timeSeriesResult.getTrend()).isNotNull();
                    assertThat(timeSeriesResult.getTrend().getTotal()).isEqualTo(37);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("트렌드 정보가 올바르게 계산되어야 한다")
    void shouldCalculateTrendCorrectly() {
        // given
        Map<String, Object> params = Map.of(
                "metric", "reviews",
                "period", "week"
        );

        when(reviewGrpcClient.getReviewCountByDateRange(anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(DateRangeCountResponse.newBuilder()
                        .addCounts(DateCount.newBuilder().setDate("2026-01-01").setCount(100).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01-02").setCount(120).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01-03").setCount(110).build())
                        .setTotalCount(330)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) result;
                    assertThat(timeSeriesResult.getTrend().getDirection())
                            .isIn("up", "down", "stable");
                    assertThat(timeSeriesResult.getTrend().getTotal()).isEqualTo(330);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("음식점 등록 시계열 데이터를 조회할 수 있다")
    void shouldGetRestaurantsTimeSeries() {
        // given
        Map<String, Object> params = Map.of(
                "metric", "restaurants",
                "period", "quarter"
        );

        when(restaurantGrpcClient.getRestaurantCountByDateRange(anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(DateRangeCountResponse.newBuilder()
                        .addCounts(DateCount.newBuilder().setDate("2025-11").setCount(30).build())
                        .addCounts(DateCount.newBuilder().setDate("2025-12").setCount(25).build())
                        .addCounts(DateCount.newBuilder().setDate("2026-01").setCount(35).build())
                        .setTotalCount(90)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) result;
                    assertThat(timeSeriesResult.getMetric()).isEqualTo("restaurants");
                    assertThat(timeSeriesResult.getDataPoints()).hasSize(3);
                })
                .verifyComplete();
    }
}
