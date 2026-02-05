package org.mesik.adminstatisticsagent.service;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.exception.BusinessException;
import org.mesik.adminstatisticsagent.exception.ErrorCode;
import org.mesik.adminstatisticsagent.tool.StatisticsTool;
import org.mesik.adminstatisticsagent.tool.ToolRegistry;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * AI Agent 서비스 구현체
 * Claude Tool Use를 활용하여 자연어 통계 질의 처리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAgentServiceImpl implements AiAgentService {

    private final ClaudeService claudeService;
    private final ToolExecutor toolExecutor;
    private final ToolRegistry toolRegistry;
    private final ChartSpecConverter chartSpecConverter;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<AiStatsResponse> processQuery(String query, Long adminId) {
        String queryId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        log.info("AI 질의 처리 시작: queryId={}, adminId={}, query={}", queryId, adminId, query);

        List<Tool> tools = buildTools();

        return claudeService.sendMessage(query, tools)
                .flatMap(message -> processMessage(message, query, queryId, tools, new ArrayList<>(), startTime))
                .doOnSuccess(response ->
                        log.info("AI 질의 처리 완료: queryId={}, processingTime={}ms",
                                queryId, response.getProcessingTimeMs()))
                .doOnError(e ->
                        log.error("AI 질의 처리 실패: queryId={}", queryId, e));
    }

    private Mono<AiStatsResponse> processMessage(
            Message message,
            String query,
            String queryId,
            List<Tool> tools,
            List<MessageParam> conversationHistory,
            long startTime
    ) {
        // Stop reason 확인
        StopReason stopReason = message.stopReason().orElse(StopReason.END_TURN);

        if (StopReason.TOOL_USE.equals(stopReason)) {
            return handleToolUse(message, query, queryId, tools, conversationHistory, startTime);
        } else {
            return handleFinalResponse(message, query, queryId, null, null, startTime);
        }
    }

    private Mono<AiStatsResponse> handleToolUse(
            Message message,
            String query,
            String queryId,
            List<Tool> tools,
            List<MessageParam> conversationHistory,
            long startTime
    ) {
        // Tool Use Block 찾기
        Optional<ToolUseBlock> toolUseBlockOpt = message.content().stream()
                .map(ContentBlock::toolUse)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();

        if (toolUseBlockOpt.isEmpty()) {
            return Mono.error(new BusinessException(ErrorCode.AI_QUERY_FAILED,
                    "Tool Use 응답에서 ToolUseBlock을 찾을 수 없습니다."));
        }

        ToolUseBlock toolUseBlock = toolUseBlockOpt.get();
        String toolName = toolUseBlock.name();
        String toolId = toolUseBlock.id();
        Object inputObj = toolUseBlock._input();

        log.info("Tool 사용 요청: toolName={}, toolId={}", toolName, toolId);

        // input을 JSON 문자열로 변환
        String inputJson;
        try {
            inputJson = objectMapper.writeValueAsString(inputObj);
        } catch (JsonProcessingException e) {
            inputJson = "{}";
        }

        return toolExecutor.execute(toolName, inputJson)
                .flatMap(toolResult -> {
                    // Tool 실행 결과를 포함하여 다시 Claude에 전달
                    String resultJson;
                    try {
                        resultJson = objectMapper.writeValueAsString(toolResult.result());
                    } catch (JsonProcessingException e) {
                        resultJson = "{}";
                    }

                    // 대화 히스토리 구성
                    List<MessageParam> newHistory = new ArrayList<>(conversationHistory);

                    // 사용자 메시지 추가 (첫 번째인 경우)
                    if (newHistory.isEmpty()) {
                        newHistory.add(MessageParam.builder()
                                .role(MessageParam.Role.USER)
                                .content(query)
                                .build());
                    }

                    // Assistant의 Tool Use 응답 추가
                    List<ContentBlockParam> assistantContent = new ArrayList<>();
                    for (ContentBlock block : message.content()) {
                        block.text().ifPresent(tb ->
                                assistantContent.add(ContentBlockParam.ofText(
                                        TextBlockParam.builder().text(tb.text()).build())));
                        block.toolUse().ifPresent(tu ->
                                assistantContent.add(ContentBlockParam.ofToolUse(
                                        ToolUseBlockParam.builder()
                                                .id(tu.id())
                                                .name(tu.name())
                                                .input(tu._input())
                                                .build())));
                    }

                    newHistory.add(MessageParam.builder()
                            .role(MessageParam.Role.ASSISTANT)
                            .content(MessageParam.Content.ofBlockParams(assistantContent))
                            .build());

                    // Tool 결과를 User 메시지로 추가
                    newHistory.add(MessageParam.builder()
                            .role(MessageParam.Role.USER)
                            .content(MessageParam.Content.ofBlockParams(List.of(
                                    ContentBlockParam.ofToolResult(
                                            ToolResultBlockParam.builder()
                                                    .toolUseId(toolId)
                                                    .content(ToolResultBlockParam.Content.ofString(resultJson))
                                                    .build()))))
                            .build());

                    // Claude에 다시 전달
                    return claudeService.sendMessages(newHistory, tools)
                            .flatMap(nextMessage -> {
                                StopReason nextStopReason = nextMessage.stopReason().orElse(StopReason.END_TURN);
                                if (StopReason.TOOL_USE.equals(nextStopReason)) {
                                    // 추가 Tool 사용 (재귀)
                                    return processMessage(nextMessage, query, queryId, tools, newHistory, startTime);
                                } else {
                                    // 최종 응답
                                    return handleFinalResponse(nextMessage, query, queryId, toolName, toolResult.result(), startTime);
                                }
                            });
                });
    }

    private Mono<AiStatsResponse> handleFinalResponse(
            Message message,
            String query,
            String queryId,
            String toolUsed,
            Object rawData,
            long startTime
    ) {
        // 텍스트 응답 추출
        String answer = message.content().stream()
                .map(ContentBlock::text)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(TextBlock::text)
                .findFirst()
                .orElse("");

        // ChartSpec 생성
        AiStatsResponse.ChartSpec chartSpec = null;
        if (toolUsed != null && rawData != null) {
            chartSpec = chartSpecConverter.convert(toolUsed, rawData);
        }

        long processingTime = System.currentTimeMillis() - startTime;

        return Mono.just(AiStatsResponse.builder()
                .queryId(queryId)
                .query(query)
                .answer(answer)
                .chartSpec(chartSpec)
                .rawData(rawData)
                .toolUsed(toolUsed)
                .processingTimeMs(processingTime)
                .build());
    }

    private List<Tool> buildTools() {
        return toolRegistry.getAllTools().stream()
                .map(this::convertToClaudeTool)
                .toList();
    }

    private Tool convertToClaudeTool(StatisticsTool statisticsTool) {
        return Tool.builder()
                .name(statisticsTool.getName())
                .description(statisticsTool.getDescription())
                .inputSchema(Tool.InputSchema.builder()
                        .putAdditionalProperty("type", JsonValue.from("object"))
                        .putAdditionalProperty("properties", JsonValue.from(
                                convertInputSchemaToMap(statisticsTool.getInputSchema())))
                        .build())
                .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> convertInputSchemaToMap(com.fasterxml.jackson.databind.JsonNode schema) {
        try {
            if (schema != null && schema.has("properties")) {
                return objectMapper.convertValue(schema.get("properties"), Map.class);
            }
            return Map.of();
        } catch (Exception e) {
            return Map.of();
        }
    }
}
