package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.ReviewStatsResult;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 리뷰 통계 조회 Tool
 * 카테고리별 평균 평점, 평점 분포 등 리뷰 관련 통계 조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewStatsTool implements StatisticsTool {

    private static final String TOOL_NAME = "getReviewStats";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final ReviewGrpcClient reviewGrpcClient;

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "리뷰 통계를 조회합니다. 카테고리별 평균 평점, 평점 분포, 전체 리뷰 수 등을 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode groupByProp = objectMapper.createObjectNode();
        groupByProp.put("type", "string");
        groupByProp.put("description", "그룹화 기준: category(카테고리별), province(지역별), rating(평점별)");
        groupByProp.put("default", "category");
        groupByProp.putArray("enum").add("category").add("province").add("rating");
        properties.set("groupBy", groupByProp);

        ObjectNode periodProp = objectMapper.createObjectNode();
        periodProp.put("type", "string");
        periodProp.put("description", "조회 기간: all(전체), month(최근 1개월), week(최근 1주)");
        periodProp.put("default", "all");
        properties.set("period", periodProp);

        schema.set("properties", properties);
        schema.putArray("required");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        String groupBy = getStringParam(params, "groupBy", "category");
        String period = getStringParam(params, "period", "all");

        log.info("ReviewStatsTool 실행: groupBy={}, period={}", groupBy, period);

        return Mono.fromCallable(() -> {
            // Mock 데이터 생성
            List<ReviewStatsResult.CategoryStats> categoryStats = List.of(
                    ReviewStatsResult.CategoryStats.builder()
                            .category("한식")
                            .reviewCount(1500)
                            .averageRating(4.3)
                            .build(),
                    ReviewStatsResult.CategoryStats.builder()
                            .category("중식")
                            .reviewCount(1200)
                            .averageRating(4.1)
                            .build(),
                    ReviewStatsResult.CategoryStats.builder()
                            .category("일식")
                            .reviewCount(800)
                            .averageRating(4.5)
                            .build(),
                    ReviewStatsResult.CategoryStats.builder()
                            .category("양식")
                            .reviewCount(600)
                            .averageRating(4.2)
                            .build(),
                    ReviewStatsResult.CategoryStats.builder()
                            .category("카페/디저트")
                            .reviewCount(900)
                            .averageRating(4.4)
                            .build()
            );

            Map<Integer, Long> ratingDistribution = Map.of(
                    5, 2500L,
                    4, 1800L,
                    3, 600L,
                    2, 80L,
                    1, 20L
            );

            return ReviewStatsResult.builder()
                    .totalReviews(5000)
                    .overallAverageRating(4.28)
                    .categoryStats(categoryStats)
                    .ratingDistribution(ratingDistribution)
                    .build();
        });
    }

    private String getStringParam(Map<String, Object> params, String key, String defaultValue) {
        Object value = params.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
