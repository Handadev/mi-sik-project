package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.CategoryDistResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 카테고리 분포 조회 Tool
 * 음식점 카테고리별, 지역별 분포 등 다양한 분포 데이터 조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryDistributionTool implements StatisticsTool {

    private static final String TOOL_NAME = "getCategoryDistribution";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final RestaurantGrpcClient restaurantGrpcClient;

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "카테고리별 분포를 조회합니다. 음식점 카테고리별 분포, 지역별 분포를 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode typeProp = objectMapper.createObjectNode();
        typeProp.put("type", "string");
        typeProp.put("description", "분포 유형: foodCategory(음식 카테고리), province(지역)");
        typeProp.put("default", "foodCategory");
        typeProp.putArray("enum").add("foodCategory").add("province");
        properties.set("type", typeProp);

        ObjectNode limitProp = objectMapper.createObjectNode();
        limitProp.put("type", "integer");
        limitProp.put("description", "조회할 카테고리 수 (기본: 10)");
        limitProp.put("default", 10);
        properties.set("limit", limitProp);

        schema.set("properties", properties);
        schema.putArray("required");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        String type = getStringParam(params, "type", "foodCategory");
        int limit = getIntParam(params, "limit", 10);

        log.info("CategoryDistributionTool 실행: type={}, limit={}", type, limit);

        if ("province".equals(type)) {
            return restaurantGrpcClient.getRestaurantCountByProvince()
                    .map(response -> {
                        long totalCount = response.getTotalCount();
                        List<CategoryDistResult.CategoryItem> categories = response.getProvinceCountsList().stream()
                                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                                .limit(limit)
                                .map(pc -> CategoryDistResult.CategoryItem.builder()
                                        .name(pc.getProvince())
                                        .count(pc.getCount())
                                        .percentage(totalCount > 0 ? Math.round((pc.getCount() * 100.0 / totalCount) * 10) / 10.0 : 0)
                                        .build())
                                .toList();

                        return (Object) CategoryDistResult.builder()
                                .distributionType(type)
                                .totalCount(totalCount)
                                .categories(categories)
                                .build();
                    });
        }

        // foodCategory
        return restaurantGrpcClient.getRestaurantStatsByGroup("CATEGORY")
                .map(response -> {
                    long totalCount = response.getTotalRestaurantCount();
                    List<CategoryDistResult.CategoryItem> categories = response.getGroupsList().stream()
                            .sorted((a, b) -> Long.compare(b.getRestaurantCount(), a.getRestaurantCount()))
                            .limit(limit)
                            .map(g -> CategoryDistResult.CategoryItem.builder()
                                    .name(g.getGroupName())
                                    .count(g.getRestaurantCount())
                                    .percentage(totalCount > 0 ? Math.round((g.getRestaurantCount() * 100.0 / totalCount) * 10) / 10.0 : 0)
                                    .build())
                            .toList();

                    return (Object) CategoryDistResult.builder()
                            .distributionType(type)
                            .totalCount(totalCount)
                            .categories(categories)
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
