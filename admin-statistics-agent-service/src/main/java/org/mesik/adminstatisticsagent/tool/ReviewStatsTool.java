package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.ReviewStatsResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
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
    private final RestaurantGrpcClient restaurantGrpcClient;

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

        if ("rating".equals(groupBy)) {
            return reviewGrpcClient.getOverallReviewStats()
                    .map(response -> {
                        Map<Integer, Long> ratingDistribution = new LinkedHashMap<>();
                        ratingDistribution.put(5, (long) response.getRating5Count());
                        ratingDistribution.put(4, (long) response.getRating4Count());
                        ratingDistribution.put(3, (long) response.getRating3Count());
                        ratingDistribution.put(2, (long) response.getRating2Count());
                        ratingDistribution.put(1, (long) response.getRating1Count());

                        return (Object) ReviewStatsResult.builder()
                                .totalReviews(response.getTotalCount())
                                .overallAverageRating(response.getAverageRating())
                                .categoryStats(List.of())
                                .ratingDistribution(ratingDistribution)
                                .build();
                    });
        }

        // category 또는 province → restaurant-service의 그룹별 집계
        String grpcGroupBy = "province".equals(groupBy) ? "PROVINCE" : "CATEGORY";
        return restaurantGrpcClient.getRestaurantStatsByGroup(grpcGroupBy)
                .map(response -> {
                    List<ReviewStatsResult.CategoryStats> categoryStats = response.getGroupsList().stream()
                            .map(g -> ReviewStatsResult.CategoryStats.builder()
                                    .category(g.getGroupName())
                                    .reviewCount(g.getTotalReviewCount())
                                    .averageRating(g.getAverageRating())
                                    .build())
                            .toList();

                    long totalReviews = categoryStats.stream().mapToLong(ReviewStatsResult.CategoryStats::getReviewCount).sum();
                    double overallAvg = categoryStats.isEmpty() ? 0.0 :
                            categoryStats.stream().mapToDouble(ReviewStatsResult.CategoryStats::getAverageRating).average().orElse(0.0);

                    return (Object) ReviewStatsResult.builder()
                            .totalReviews(totalReviews)
                            .overallAverageRating(Math.round(overallAvg * 100) / 100.0)
                            .categoryStats(categoryStats)
                            .ratingDistribution(Map.of())
                            .build();
                });
    }

    private String getStringParam(Map<String, Object> params, String key, String defaultValue) {
        Object value = params.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
