package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.CategoryDistResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.restaurant.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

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

        when(restaurantGrpcClient.getRestaurantStatsByGroup(anyString()))
                .thenReturn(Mono.just(StatsGroupResponse.newBuilder()
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("한식").setRestaurantCount(100)
                                .setTotalReviewCount(500).setAverageRating(4.3).build())
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("중식").setRestaurantCount(80)
                                .setTotalReviewCount(300).setAverageRating(4.1).build())
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("일식").setRestaurantCount(60)
                                .setTotalReviewCount(200).setAverageRating(4.5).build())
                        .setTotalRestaurantCount(240)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(CategoryDistResult.class);
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    assertThat(distResult.getDistributionType()).isEqualTo("foodCategory");
                    assertThat(distResult.getCategories()).hasSize(3);
                    assertThat(distResult.getTotalCount()).isEqualTo(240);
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

        when(restaurantGrpcClient.getRestaurantCountByProvince())
                .thenReturn(Mono.just(ProvinceCountResponse.newBuilder()
                        .addProvinceCounts(ProvinceCount.newBuilder().setProvince("서울").setCount(150).build())
                        .addProvinceCounts(ProvinceCount.newBuilder().setProvince("경기").setCount(100).build())
                        .addProvinceCounts(ProvinceCount.newBuilder().setProvince("부산").setCount(50).build())
                        .setTotalCount(300)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    assertThat(distResult.getDistributionType()).isEqualTo("province");
                    assertThat(distResult.getCategories()).hasSize(3);
                    assertThat(distResult.getTotalCount()).isEqualTo(300);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("퍼센티지가 올바르게 계산되어야 한다")
    void shouldCalculatePercentageCorrectly() {
        // given
        Map<String, Object> params = Map.of("type", "foodCategory");

        when(restaurantGrpcClient.getRestaurantStatsByGroup(anyString()))
                .thenReturn(Mono.just(StatsGroupResponse.newBuilder()
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("한식").setRestaurantCount(50)
                                .setTotalReviewCount(200).setAverageRating(4.0).build())
                        .addGroups(GroupStats.newBuilder()
                                .setGroupName("중식").setRestaurantCount(50)
                                .setTotalReviewCount(200).setAverageRating(4.0).build())
                        .setTotalRestaurantCount(100)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    CategoryDistResult distResult = (CategoryDistResult) result;
                    double totalPercentage = distResult.getCategories().stream()
                            .mapToDouble(CategoryDistResult.CategoryItem::getPercentage)
                            .sum();
                    assertThat(totalPercentage).isEqualTo(100.0);
                })
                .verifyComplete();
    }
}
