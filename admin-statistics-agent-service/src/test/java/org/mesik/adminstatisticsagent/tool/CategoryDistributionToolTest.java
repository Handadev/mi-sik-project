package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.CategoryDistResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CategoryDistributionToolTest {

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    private CategoryDistributionTool tool;

    @BeforeEach
    void setUp() {
        tool = new CategoryDistributionTool(restaurantGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getCategoryDistribution이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getCategoryDistribution");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("분포");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("type")).isTrue();
    }

    @Test
    @DisplayName("음식 카테고리별 분포를 조회할 수 있다")
    void shouldGetFoodCategoryDistribution() {
        // given
        Map<String, Object> params = Map.of(
                "type", "foodCategory",
                "limit", 10
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(CategoryDistResult.class);
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    assertThat(distResult.getDistributionType()).isEqualTo("foodCategory");
                    assertThat(distResult.getCategories()).isNotEmpty();
                    assertThat(distResult.getTotalCount()).isPositive();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("지역별 분포를 조회할 수 있다")
    void shouldGetProvinceDistribution() {
        // given
        Map<String, Object> params = Map.of(
                "type", "province"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    assertThat(distResult.getDistributionType()).isEqualTo("province");
                    assertThat(distResult.getCategories()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("퍼센티지 합이 100%에 근접해야 한다")
    void shouldHavePercentageSumNearHundred() {
        // given
        Map<String, Object> params = Map.of("type", "foodCategory");

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    double totalPercentage = distResult.getCategories().stream()
                            .mapToDouble(CategoryDistResult.CategoryItem::getPercentage)
                            .sum();
                    assertThat(totalPercentage).isBetween(99.0, 101.0);
                })
                .verifyComplete();
    }
}
