package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.ReviewStatsResult;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ReviewStatsToolTest {

    @Mock
    private ReviewGrpcClient reviewGrpcClient;

    private ReviewStatsTool tool;

    @BeforeEach
    void setUp() {
        tool = new ReviewStatsTool(reviewGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getReviewStats이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getReviewStats");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("리뷰");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("groupBy")).isTrue();
    }

    @Test
    @DisplayName("카테고리별 리뷰 통계를 조회할 수 있다")
    void shouldGetReviewStatsByCategory() {
        // given
        Map<String, Object> params = Map.of(
                "groupBy", "category",
                "period", "all"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(ReviewStatsResult.class);
                    ReviewStatsResult statsResult = (ReviewStatsResult) result;
                    assertThat(statsResult.getTotalReviews()).isPositive();
                    assertThat(statsResult.getCategoryStats()).isNotEmpty();
                    assertThat(statsResult.getRatingDistribution()).isNotEmpty();
                })
                .verifyComplete();
    }
}
