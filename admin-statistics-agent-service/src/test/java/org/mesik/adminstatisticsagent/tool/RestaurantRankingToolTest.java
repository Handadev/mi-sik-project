package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.RestaurantRankingResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.restaurant.grpc.RankedRestaurant;
import org.mesik.restaurant.grpc.TopRestaurantsResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantRankingToolTest {

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    private RestaurantRankingTool tool;

    @BeforeEach
    void setUp() {
        tool = new RestaurantRankingTool(restaurantGrpcClient, reviewGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getRestaurantRanking이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getRestaurantRanking");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("순위");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("limit")).isTrue();
        assertThat(schema.get("properties").has("criteria")).isTrue();
    }

    @Test
    @DisplayName("리뷰 수 기준 음식점 순위를 조회할 수 있다")
    void shouldGetRestaurantRankingByReviewCount() {
        // given
        Map<String, Object> params = Map.of(
                "limit", 10,
                "criteria", "reviewCount"
        );

        when(restaurantGrpcClient.getTopRestaurants(anyInt(), anyString(), any(), any()))
                .thenReturn(Mono.just(TopRestaurantsResponse.newBuilder()
                        .addRestaurants(RankedRestaurant.newBuilder()
                                .setRank(1).setRestaurantId("r1").setName("맛집1")
                                .setMainCategory("한식").setProvince("서울")
                                .setAverageRating(4.5).setReviewCount(100)
                                .build())
                        .addRestaurants(RankedRestaurant.newBuilder()
                                .setRank(2).setRestaurantId("r2").setName("맛집2")
                                .setMainCategory("중식").setProvince("경기")
                                .setAverageRating(4.2).setReviewCount(80)
                                .build())
                        .setSortCriteria("REVIEW_COUNT")
                        .setTotalCount(2)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(RestaurantRankingResult.class);
                    RestaurantRankingResult rankingResult = (RestaurantRankingResult) result;
                    assertThat(rankingResult.getRankingCriteria()).isEqualTo("reviewCount");
                    assertThat(rankingResult.getRestaurants()).hasSize(2);
                    assertThat(rankingResult.getRestaurants().get(0).getName()).isEqualTo("맛집1");
                    assertThat(rankingResult.getTotalCount()).isEqualTo(2);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("평점 기준 음식점 순위를 조회할 수 있다")
    void shouldGetRestaurantRankingByRating() {
        // given
        Map<String, Object> params = Map.of(
                "limit", 5,
                "criteria", "rating"
        );

        when(restaurantGrpcClient.getTopRestaurants(anyInt(), anyString(), any(), any()))
                .thenReturn(Mono.just(TopRestaurantsResponse.newBuilder()
                        .addRestaurants(RankedRestaurant.newBuilder()
                                .setRank(1).setRestaurantId("r1").setName("맛집1")
                                .setMainCategory("일식").setProvince("서울")
                                .setAverageRating(4.9).setReviewCount(50)
                                .build())
                        .setSortCriteria("RATING")
                        .setTotalCount(1)
                        .build()));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    RestaurantRankingResult rankingResult = (RestaurantRankingResult) result;
                    assertThat(rankingResult.getRankingCriteria()).isEqualTo("rating");
                    assertThat(rankingResult.getRestaurants()).hasSize(1);
                })
                .verifyComplete();
    }
}
