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
        return "카테고리별 분포를 조회합니다. 음식점 카테고리별 분포, 지역별 분포, 가격대별 분포 등을 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode typeProp = objectMapper.createObjectNode();
        typeProp.put("type", "string");
        typeProp.put("description", "분포 유형: foodCategory(음식 카테고리), province(지역), priceRange(가격대)");
        typeProp.put("default", "foodCategory");
        typeProp.putArray("enum").add("foodCategory").add("province").add("priceRange");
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

        return Mono.fromCallable(() -> {
            List<CategoryDistResult.CategoryItem> categories = switch (type) {
                case "province" -> generateProvinceDistribution();
                case "priceRange" -> generatePriceRangeDistribution();
                default -> generateFoodCategoryDistribution();
            };

            long totalCount = categories.stream()
                    .mapToLong(CategoryDistResult.CategoryItem::getCount)
                    .sum();

            // limit 적용
            List<CategoryDistResult.CategoryItem> limitedCategories = categories.stream()
                    .limit(limit)
                    .toList();

            return CategoryDistResult.builder()
                    .distributionType(type)
                    .totalCount(totalCount)
                    .categories(limitedCategories)
                    .build();
        });
    }

    private List<CategoryDistResult.CategoryItem> generateFoodCategoryDistribution() {
        long total = 5000;
        return List.of(
                createItem("한식", 1500, total),
                createItem("중식", 900, total),
                createItem("일식", 800, total),
                createItem("양식", 600, total),
                createItem("카페/디저트", 500, total),
                createItem("분식", 300, total),
                createItem("치킨", 200, total),
                createItem("피자", 100, total),
                createItem("기타", 100, total)
        );
    }

    private List<CategoryDistResult.CategoryItem> generateProvinceDistribution() {
        long total = 5000;
        return List.of(
                createItem("서울", 1800, total),
                createItem("경기", 1200, total),
                createItem("부산", 500, total),
                createItem("대구", 350, total),
                createItem("인천", 300, total),
                createItem("광주", 250, total),
                createItem("대전", 200, total),
                createItem("울산", 150, total),
                createItem("세종", 50, total),
                createItem("기타", 200, total)
        );
    }

    private List<CategoryDistResult.CategoryItem> generatePriceRangeDistribution() {
        long total = 5000;
        return List.of(
                createItem("1만원 미만", 1200, total),
                createItem("1-2만원", 1800, total),
                createItem("2-3만원", 1000, total),
                createItem("3-5만원", 600, total),
                createItem("5만원 이상", 400, total)
        );
    }

    private CategoryDistResult.CategoryItem createItem(String name, long count, long total) {
        return CategoryDistResult.CategoryItem.builder()
                .name(name)
                .count(count)
                .percentage(Math.round((count * 100.0 / total) * 10) / 10.0)
                .build();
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
