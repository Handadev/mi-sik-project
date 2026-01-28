package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.RestaurantRankingResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.restaurant.grpc.ProvinceCount;
import org.mesik.restaurant.grpc.ProvinceCountResponse;
import org.mesik.restaurant.grpc.RestaurantResponse;
import org.mesik.restaurant.grpc.RestaurantStatsResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RestaurantRankingToolTest {

    @Mock
    private RestaurantGrpcClient restaurantGrpcClient;

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    @Mock
    private RestaurantStatsResponse mockStatsResponse1;

    @Mock
    private RestaurantStatsResponse mockStatsResponse2;

    @Mock
    private RestaurantResponse mockRestaurantResponse1;

    @Mock
    private RestaurantResponse mockRestaurantResponse2;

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

        when(mockStatsResponse1.getRestaurantId()).thenReturn("rest-1");
        when(mockStatsResponse1.getReviewCount()).thenReturn(100L);
        when(mockStatsResponse1.getAverageRating()).thenReturn(4.5);

        when(mockStatsResponse2.getRestaurantId()).thenReturn("rest-2");
        when(mockStatsResponse2.getReviewCount()).thenReturn(80L);
        when(mockStatsResponse2.getAverageRating()).thenReturn(4.2);

        when(mockRestaurantResponse1.getId()).thenReturn("rest-1");
        when(mockRestaurantResponse1.getName()).thenReturn("맛집1");

        when(mockRestaurantResponse2.getId()).thenReturn("rest-2");
        when(mockRestaurantResponse2.getName()).thenReturn("맛집2");

        when(restaurantGrpcClient.getRestaurantById("rest-1"))
                .thenReturn(Mono.just(mockRestaurantResponse1));
        when(restaurantGrpcClient.getRestaurantById("rest-2"))
                .thenReturn(Mono.just(mockRestaurantResponse2));

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(RestaurantRankingResult.class);
                    RestaurantRankingResult rankingResult = (RestaurantRankingResult) result;
                    assertThat(rankingResult.getRankingCriteria()).isEqualTo("reviewCount");
                })
                .verifyComplete();
    }
}
