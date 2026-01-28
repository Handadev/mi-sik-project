package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.adminstatisticsagent.dto.tool.SearchTrendsResult;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SearchKeywordTrendsToolTest {

    private SearchKeywordTrendsTool tool;

    @BeforeEach
    void setUp() {
        tool = new SearchKeywordTrendsTool();
    }

    @Test
    @DisplayName("Tool 이름이 getSearchKeywordTrends이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getSearchKeywordTrends");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("검색어");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("limit")).isTrue();
        assertThat(schema.get("properties").has("period")).isTrue();
    }

    @Test
    @DisplayName("인기 검색어 순위를 조회할 수 있다")
    void shouldGetKeywordTrends() {
        // given
        Map<String, Object> params = Map.of(
                "limit", 10,
                "period", "week"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(SearchTrendsResult.class);
                    SearchTrendsResult trendsResult = (SearchTrendsResult) result;
                    assertThat(trendsResult.getPeriod()).isEqualTo("week");
                    assertThat(trendsResult.getKeywords()).hasSize(10);
                    assertThat(trendsResult.getKeywords().get(0).getRank()).isEqualTo(1);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("급상승 검색어를 포함할 수 있다")
    void shouldIncludeRisingKeywords() {
        // given
        Map<String, Object> params = Map.of(
                "includeRising", true
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    SearchTrendsResult trendsResult = (SearchTrendsResult) result;
                    assertThat(trendsResult.getRisingKeywords()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("검색어 순위가 올바르게 정렬되어야 한다")
    void shouldHaveCorrectRanking() {
        // given
        Map<String, Object> params = Map.of("limit", 5);

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    SearchTrendsResult trendsResult = (SearchTrendsResult) result;
                    for (int i = 0; i < trendsResult.getKeywords().size(); i++) {
                        assertThat(trendsResult.getKeywords().get(i).getRank()).isEqualTo(i + 1);
                    }
                })
                .verifyComplete();
    }
}
