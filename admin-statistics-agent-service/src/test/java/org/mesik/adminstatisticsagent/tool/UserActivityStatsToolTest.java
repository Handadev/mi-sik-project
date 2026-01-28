package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.tool.UserActivityResult;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class UserActivityStatsToolTest {

    @Mock
    private UserGrpcClient userGrpcClient;

    private UserActivityStatsTool tool;

    @BeforeEach
    void setUp() {
        tool = new UserActivityStatsTool(userGrpcClient);
    }

    @Test
    @DisplayName("Tool 이름이 getUserActivityStats이어야 한다")
    void shouldHaveCorrectName() {
        assertThat(tool.getName()).isEqualTo("getUserActivityStats");
    }

    @Test
    @DisplayName("Tool 설명이 올바르게 반환되어야 한다")
    void shouldHaveDescription() {
        assertThat(tool.getDescription()).isNotBlank();
        assertThat(tool.getDescription()).contains("활동");
    }

    @Test
    @DisplayName("입력 스키마가 올바르게 정의되어야 한다")
    void shouldHaveInputSchema() {
        JsonNode schema = tool.getInputSchema();

        assertThat(schema).isNotNull();
        assertThat(schema.get("type").asText()).isEqualTo("object");
        assertThat(schema.get("properties")).isNotNull();
        assertThat(schema.get("properties").has("activityType")).isTrue();
        assertThat(schema.get("properties").has("pattern")).isTrue();
    }

    @Test
    @DisplayName("전체 사용자 활동 통계를 조회할 수 있다")
    void shouldGetAllActivityStats() {
        // given
        Map<String, Object> params = Map.of(
                "activityType", "all",
                "pattern", "both"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    assertThat(result).isInstanceOf(UserActivityResult.class);
                    UserActivityResult activityResult = (UserActivityResult) result;
                    assertThat(activityResult.getActivityType()).isEqualTo("all");
                    assertThat(activityResult.getTotalUsers()).isPositive();
                    assertThat(activityResult.getActiveUsers()).isPositive();
                    assertThat(activityResult.getWeeklyPattern()).isNotEmpty();
                    assertThat(activityResult.getHourlyPattern()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("요일별 활동 패턴을 조회할 수 있다")
    void shouldGetWeeklyPattern() {
        // given
        Map<String, Object> params = Map.of(
                "pattern", "weekly"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    UserActivityResult activityResult = (UserActivityResult) result;
                    assertThat(activityResult.getWeeklyPattern()).hasSize(7);
                    assertThat(activityResult.getHourlyPattern()).isNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("시간대별 활동 패턴을 조회할 수 있다")
    void shouldGetHourlyPattern() {
        // given
        Map<String, Object> params = Map.of(
                "pattern", "hourly"
        );

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    UserActivityResult activityResult = (UserActivityResult) result;
                    assertThat(activityResult.getHourlyPattern()).hasSize(24);
                    assertThat(activityResult.getWeeklyPattern()).isNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("활동 유형별 통계가 포함되어야 한다")
    void shouldIncludeActivityByType() {
        // given
        Map<String, Object> params = Map.of();

        // when & then
        StepVerifier.create(tool.execute(params))
                .assertNext(result -> {
                    UserActivityResult activityResult = (UserActivityResult) result;
                    assertThat(activityResult.getActivityByType()).isNotEmpty();
                    assertThat(activityResult.getActivityByType()).containsKeys("review", "bookmark", "search");
                })
                .verifyComplete();
    }
}
