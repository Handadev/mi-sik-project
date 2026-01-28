package org.mesik.adminstatisticsagent.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.exception.BusinessException;
import org.mesik.adminstatisticsagent.tool.StatisticsTool;
import org.mesik.adminstatisticsagent.tool.ToolRegistry;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ToolExecutorTest {

    @Mock
    private ToolRegistry toolRegistry;

    @Mock
    private StatisticsTool mockTool;

    private ToolExecutor toolExecutor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        toolExecutor = new ToolExecutor(toolRegistry, objectMapper);
    }

    @Test
    @DisplayName("유효한 Tool을 실행할 수 있다")
    void shouldExecuteValidTool() {
        // given
        String toolName = "testTool";
        String inputJson = "{\"limit\": 10}";
        Map<String, Object> expectedResult = Map.of("data", List.of(1, 2, 3));

        when(toolRegistry.getTool(toolName)).thenReturn(Optional.of(mockTool));
        when(mockTool.getName()).thenReturn(toolName);
        when(mockTool.execute(any())).thenReturn(Mono.just(expectedResult));

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(result -> {
                    assertThat(result.toolName()).isEqualTo(toolName);
                    assertThat(result.result()).isEqualTo(expectedResult);
                    assertThat(result.executionTimeMs()).isGreaterThanOrEqualTo(0);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 Tool 실행 시 에러를 반환한다")
    void shouldReturnErrorForNonExistentTool() {
        // given
        String toolName = "nonExistentTool";
        String inputJson = "{}";

        when(toolRegistry.getTool(toolName)).thenReturn(Optional.empty());

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .expectErrorMatches(e -> e instanceof BusinessException
                        && e.getMessage().contains("알 수 없는 Tool"))
                .verify();
    }

    @Test
    @DisplayName("빈 JSON 입력을 처리할 수 있다")
    void shouldHandleEmptyJsonInput() {
        // given
        String toolName = "testTool";
        String inputJson = "";

        when(toolRegistry.getTool(toolName)).thenReturn(Optional.of(mockTool));
        when(mockTool.getName()).thenReturn(toolName);
        when(mockTool.execute(eq(Map.of()))).thenReturn(Mono.just("result"));

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .assertNext(result -> {
                    assertThat(result.result()).isEqualTo("result");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("null JSON 입력을 처리할 수 있다")
    void shouldHandleNullJsonInput() {
        // given
        String toolName = "testTool";

        when(toolRegistry.getTool(toolName)).thenReturn(Optional.of(mockTool));
        when(mockTool.getName()).thenReturn(toolName);
        when(mockTool.execute(eq(Map.of()))).thenReturn(Mono.just("result"));

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, null))
                .assertNext(result -> {
                    assertThat(result.result()).isEqualTo("result");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Tool 실행 중 예외 발생 시 에러를 반환한다")
    void shouldReturnErrorWhenToolExecutionFails() {
        // given
        String toolName = "testTool";
        String inputJson = "{}";

        when(toolRegistry.getTool(toolName)).thenReturn(Optional.of(mockTool));
        when(mockTool.getName()).thenReturn(toolName);
        when(mockTool.execute(any())).thenReturn(Mono.error(new RuntimeException("Tool error")));

        // when & then
        StepVerifier.create(toolExecutor.execute(toolName, inputJson))
                .expectErrorMatches(e -> e instanceof BusinessException
                        && e.getMessage().contains("Tool 실행 실패"))
                .verify();
    }
}
