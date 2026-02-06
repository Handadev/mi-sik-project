package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.RestaurantRankingResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 음식점 순위 조회 Tool
 * 리뷰 수, 평균 평점 등 다양한 기준으로 음식점 순위 조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantRankingTool implements StatisticsTool {

    private static final String TOOL_NAME = "getRestaurantRanking";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final RestaurantGrpcClient restaurantGrpcClient;
    private final ReviewGrpcClient reviewGrpcClient;

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "음식점 순위를 조회합니다. 리뷰 수, 평균 평점, 최근 인기도 등 다양한 기준으로 순위를 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode limitProp = objectMapper.createObjectNode();
        limitProp.put("type", "integer");
        limitProp.put("description", "조회할 순위 개수 (기본: 10, 최대: 100)");
        limitProp.put("default", 10);
        properties.set("limit", limitProp);

        ObjectNode criteriaProp = objectMapper.createObjectNode();
        criteriaProp.put("type", "string");
        criteriaProp.put("description", "정렬 기준: reviewCount(리뷰 수), rating(평균 평점), recent(최근 인기도)");
        criteriaProp.put("default", "reviewCount");
        criteriaProp.putArray("enum").add("reviewCount").add("rating").add("recent");
        properties.set("criteria", criteriaProp);

        ObjectNode categoryProp = objectMapper.createObjectNode();
        categoryProp.put("type", "string");
        categoryProp.put("description", "필터링할 카테고리 (선택, 예: 한식, 중식, 일식)");
        properties.set("category", categoryProp);

        ObjectNode provinceProp = objectMapper.createObjectNode();
        provinceProp.put("type", "string");
        provinceProp.put("description", "필터링할 지역 (선택, 예: 서울, 경기)");
        properties.set("province", provinceProp);

        schema.set("properties", properties);
        schema.putArray("required");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        int limit = getIntParam(params, "limit", 10);
        String criteria = getStringParam(params, "criteria", "reviewCount");
        String category = getStringParam(params, "category", null);
        String province = getStringParam(params, "province", null);

        log.info("RestaurantRankingTool 실행: limit={}, criteria={}, category={}, province={}",
                limit, criteria, category, province);

        String grpcCriteria = switch (criteria) {
            case "rating" -> "RATING";
            case "recent" -> "RECENT";
            default -> "REVIEW_COUNT";
        };

        return restaurantGrpcClient.getTopRestaurants(limit, grpcCriteria, category, province)
                .map(response -> {
                    List<RestaurantRankingResult.RankedRestaurant> restaurants = response.getRestaurantsList().stream()
                            .map(r -> RestaurantRankingResult.RankedRestaurant.builder()
                                    .rank(r.getRank())
                                    .restaurantId(r.getRestaurantId())
                                    .name(r.getName())
                                    .category(r.getMainCategory())
                                    .averageRating(r.getAverageRating())
                                    .reviewCount(r.getReviewCount())
                                    .province(r.getProvince())
                                    .build())
                            .toList();

                    return (Object) RestaurantRankingResult.builder()
                            .restaurants(restaurants)
                            .rankingCriteria(criteria)
                            .totalCount(response.getTotalCount())
                            .build();
                });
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
}
