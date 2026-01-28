package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.SearchTrendsResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 검색어 트렌드 조회 Tool
 * 인기 검색어, 급상승 검색어 등 검색 트렌드 조회
 */
@Slf4j
@Component
public class SearchKeywordTrendsTool implements StatisticsTool {

    private static final String TOOL_NAME = "getSearchKeywordTrends";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "검색어 트렌드를 조회합니다. 인기 검색어 Top N, 급상승 검색어, 검색어별 검색 횟수 등을 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode limitProp = objectMapper.createObjectNode();
        limitProp.put("type", "integer");
        limitProp.put("description", "조회할 검색어 수 (기본: 10, 최대: 50)");
        limitProp.put("default", 10);
        properties.set("limit", limitProp);

        ObjectNode periodProp = objectMapper.createObjectNode();
        periodProp.put("type", "string");
        periodProp.put("description", "조회 기간: today(오늘), week(최근 7일), month(최근 30일)");
        periodProp.put("default", "week");
        periodProp.putArray("enum").add("today").add("week").add("month");
        properties.set("period", periodProp);

        ObjectNode includeRisingProp = objectMapper.createObjectNode();
        includeRisingProp.put("type", "boolean");
        includeRisingProp.put("description", "급상승 검색어 포함 여부 (기본: true)");
        includeRisingProp.put("default", true);
        properties.set("includeRising", includeRisingProp);

        schema.set("properties", properties);
        schema.putArray("required");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        int limit = getIntParam(params, "limit", 10);
        String period = getStringParam(params, "period", "week");
        boolean includeRising = getBooleanParam(params, "includeRising", true);

        log.info("SearchKeywordTrendsTool 실행: limit={}, period={}, includeRising={}",
                limit, period, includeRising);

        return Mono.fromCallable(() -> {
            List<SearchTrendsResult.KeywordTrend> keywords = generateMockKeywords(limit);
            List<String> risingKeywords = includeRising ? generateRisingKeywords() : List.of();

            return SearchTrendsResult.builder()
                    .period(period)
                    .keywords(keywords)
                    .risingKeywords(risingKeywords)
                    .build();
        });
    }

    private List<SearchTrendsResult.KeywordTrend> generateMockKeywords(int limit) {
        List<String> mockKeywords = List.of(
                "맛집", "분위기 좋은", "데이트", "회식", "가성비",
                "혼밥", "브런치", "스테이크", "파스타", "라멘",
                "삼겹살", "치킨", "피자", "초밥", "떡볶이"
        );

        List<SearchTrendsResult.KeywordTrend> keywords = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, mockKeywords.size()); i++) {
            long baseCount = 10000 - (i * 500L);
            double changeRate = Math.random() * 40 - 20;
            String trend = changeRate > 10 ? "rising" : changeRate < -10 ? "falling" : "stable";

            keywords.add(SearchTrendsResult.KeywordTrend.builder()
                    .rank(i + 1)
                    .keyword(mockKeywords.get(i))
                    .searchCount(baseCount)
                    .changeRate(Math.round(changeRate * 10) / 10.0)
                    .trend(trend)
                    .build());
        }

        return keywords;
    }

    private List<String> generateRisingKeywords() {
        return List.of("오마카세", "빵집", "와인바", "감성카페", "루프탑");
    }

    private int getIntParam(Map<String, Object> params, String key, int defaultValue) {
        Object value = params.get(key);
        if (value == null) return defaultValue;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String getStringParam(Map<String, Object> params, String key, String defaultValue) {
        Object value = params.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private boolean getBooleanParam(Map<String, Object> params, String key, boolean defaultValue) {
        Object value = params.get(key);
        if (value == null) return defaultValue;
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.parseBoolean(value.toString());
    }
}
