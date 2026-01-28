package org.mesik.adminstatisticsagent.service;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.dto.tool.RestaurantRankingResult;
import org.mesik.adminstatisticsagent.tool.ToolRegistry;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiAgentServiceTest {

    @Mock
    private ClaudeService claudeService;

    @Mock
    private ToolExecutor toolExecutor;

    @Mock
    private ToolRegistry toolRegistry;

    @Mock
    private ChartSpecConverter chartSpecConverter;

    @Mock
    private Message mockToolUseMessage;

    @Mock
    private Message mockFinalMessage;

    private AiAgentServiceImpl aiAgentService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        aiAgentService = new AiAgentServiceImpl(
                claudeService, toolExecutor, toolRegistry, chartSpecConverter, objectMapper
        );
    }

    @Test
    @DisplayName("단순 텍스트 응답 질의를 처리할 수 있다")
    void shouldProcessSimpleTextQuery() {
        // given
        String query = "안녕하세요";
        Long adminId = 1L;

        TextBlock textBlock = mock(TextBlock.class);
        when(textBlock.text()).thenReturn("안녕하세요! 어떤 통계 정보를 원하시나요?");

        ContentBlock contentBlock = mock(ContentBlock.class);
        when(contentBlock.text()).thenReturn(Optional.of(textBlock));
        when(contentBlock.toolUse()).thenReturn(Optional.empty());

        when(mockFinalMessage.content()).thenReturn(List.of(contentBlock));
        when(mockFinalMessage.stopReason()).thenReturn(Optional.of(StopReason.END_TURN));

        when(claudeService.sendMessage(any(), any())).thenReturn(Mono.just(mockFinalMessage));

        // when & then
        StepVerifier.create(aiAgentService.processQuery(query, adminId))
                .assertNext(response -> {
                    assertThat(response).isNotNull();
                    assertThat(response.getQuery()).isEqualTo(query);
                    assertThat(response.getAnswer()).contains("안녕하세요");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Tool Use가 필요한 질의를 처리할 수 있다")
    void shouldProcessToolUseQuery() {
        // given
        String query = "리뷰 많은 음식점 10개 알려줘";
        Long adminId = 1L;

        // Tool Use 응답 설정
        ToolUseBlock toolUseBlock = mock(ToolUseBlock.class);
        when(toolUseBlock.name()).thenReturn("getRestaurantRanking");
        when(toolUseBlock.id()).thenReturn("tool-use-id-1");
        when(toolUseBlock._input()).thenReturn(JsonValue.from(Map.of("limit", 10, "criteria", "reviewCount")));

        ContentBlock toolUseContentBlock = mock(ContentBlock.class);
        when(toolUseContentBlock.text()).thenReturn(Optional.empty());
        when(toolUseContentBlock.toolUse()).thenReturn(Optional.of(toolUseBlock));

        when(mockToolUseMessage.content()).thenReturn(List.of(toolUseContentBlock));
        when(mockToolUseMessage.stopReason()).thenReturn(Optional.of(StopReason.TOOL_USE));

        // Tool 실행 결과 설정
        RestaurantRankingResult toolResult = RestaurantRankingResult.builder()
                .rankingCriteria("reviewCount")
                .totalCount(10)
                .restaurants(List.of())
                .build();
        when(toolExecutor.execute(any(), any()))
                .thenReturn(Mono.just(new ToolExecutor.ToolExecutionResult(
                        "getRestaurantRanking", toolResult, 100L)));

        // 최종 응답 설정
        TextBlock textBlock = mock(TextBlock.class);
        when(textBlock.text()).thenReturn("리뷰가 많은 음식점 순위입니다.");

        ContentBlock textContentBlock = mock(ContentBlock.class);
        when(textContentBlock.text()).thenReturn(Optional.of(textBlock));
        when(textContentBlock.toolUse()).thenReturn(Optional.empty());

        when(mockFinalMessage.content()).thenReturn(List.of(textContentBlock));
        when(mockFinalMessage.stopReason()).thenReturn(Optional.of(StopReason.END_TURN));

        when(claudeService.sendMessage(any(), any()))
                .thenReturn(Mono.just(mockToolUseMessage));
        when(claudeService.sendMessages(any(), any()))
                .thenReturn(Mono.just(mockFinalMessage));

        // Chart Spec 설정
        AiStatsResponse.ChartSpec chartSpec = AiStatsResponse.ChartSpec.builder()
                .chartType("bar")
                .title("음식점 순위")
                .build();
        when(chartSpecConverter.convert(any(), any())).thenReturn(chartSpec);

        // when & then
        StepVerifier.create(aiAgentService.processQuery(query, adminId))
                .assertNext(response -> {
                    assertThat(response).isNotNull();
                    assertThat(response.getQuery()).isEqualTo(query);
                    assertThat(response.getToolUsed()).isEqualTo("getRestaurantRanking");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("queryId가 생성되어야 한다")
    void shouldGenerateQueryId() {
        // given
        String query = "테스트 질의";
        Long adminId = 1L;

        TextBlock textBlock = mock(TextBlock.class);
        when(textBlock.text()).thenReturn("응답");

        ContentBlock contentBlock = mock(ContentBlock.class);
        when(contentBlock.text()).thenReturn(Optional.of(textBlock));
        when(contentBlock.toolUse()).thenReturn(Optional.empty());

        when(mockFinalMessage.content()).thenReturn(List.of(contentBlock));
        when(mockFinalMessage.stopReason()).thenReturn(Optional.of(StopReason.END_TURN));
        when(claudeService.sendMessage(any(), any())).thenReturn(Mono.just(mockFinalMessage));

        // when & then
        StepVerifier.create(aiAgentService.processQuery(query, adminId))
                .assertNext(response -> {
                    assertThat(response.getQueryId()).isNotNull();
                    assertThat(response.getQueryId()).isNotBlank();
                })
                .verifyComplete();
    }
}
