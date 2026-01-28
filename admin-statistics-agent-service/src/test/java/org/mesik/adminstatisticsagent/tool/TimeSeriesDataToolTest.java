package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.adminstatisticsagent.dto.tool.TimeSeriesResult;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TimeSeriesDataToolTest {

    private TimeSeriesDataTool tool;

    @BeforeEach
    void setUp() {
        tool = new TimeSeriesDataTool();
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

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(TimeSeriesResult.class);
                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) result;
                    assertThat(timeSeriesResult.getMetric()).isEqualTo("newUsers");
                    assertThat(timeSeriesResult.getPeriod()).isEqualTo("month");
                    assertThat(timeSeriesResult.getDataPoints()).isNotEmpty();
                    assertThat(timeSeriesResult.getTrend()).isNotNull();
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

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    TimeSeriesResult timeSeriesResult = (TimeSeriesResult) result;
                    assertThat(timeSeriesResult.getTrend().getDirection())
                            .isIn("up", "down", "stable");
                    assertThat(timeSeriesResult.getTrend().getTotal()).isPositive();
                })
                .verifyComplete();
    }
}
