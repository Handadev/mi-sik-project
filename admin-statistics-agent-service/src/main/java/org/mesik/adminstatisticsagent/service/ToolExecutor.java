package org.mesik.adminstatisticsagent.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.exception.BusinessException;
import org.mesik.adminstatisticsagent.exception.ErrorCode;
import org.mesik.adminstatisticsagent.tool.StatisticsTool;
import org.mesik.adminstatisticsagent.tool.ToolRegistry;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Tool 실행기
 * Claude가 선택한 Tool을 실행하고 결과 반환
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolExecutor {

    private final ToolRegistry toolRegistry;
    private final ObjectMapper objectMapper;

    /**
     * Tool 실행
     * @param toolName 실행할 Tool 이름
     * @param inputJson Tool 입력 (JSON 문자열)
     * @return Tool 실행 결과
     */
    public Mono<ToolExecutionResult> execute(String toolName, String inputJson) {
        log.info("Tool 실행 시작: name={}, input={}", toolName, inputJson);

        return toolRegistry.getTool(toolName)
                .map(tool -> executeToolInternal(tool, inputJson))
                .orElseGet(() -> {
                    log.error("알 수 없는 Tool: {}", toolName);
                    return Mono.error(new BusinessException(ErrorCode.TOOL_EXECUTION_FAILED,
                            "알 수 없는 Tool: " + toolName));
                });
    }

    private Mono<ToolExecutionResult> executeToolInternal(StatisticsTool tool, String inputJson) {
        return Mono.defer(() -> {
            try {
                Map<String, Object> params = parseInput(inputJson);
                long startTime = System.currentTimeMillis();

                return tool.execute(params)
                        .map(result -> {
                            long executionTime = System.currentTimeMillis() - startTime;
                            log.info("Tool 실행 완료: name={}, executionTime={}ms",
                                    tool.getName(), executionTime);
                            return new ToolExecutionResult(tool.getName(), result, executionTime);
                        })
                        .onErrorResume(e -> {
                            log.error("Tool 실행 실패: name={}", tool.getName(), e);
                            return Mono.error(new BusinessException(ErrorCode.TOOL_EXECUTION_FAILED,
                                    "Tool 실행 실패: " + e.getMessage()));
                        });
            } catch (Exception e) {
                log.error("Tool 입력 파싱 실패: {}", e.getMessage());
                return Mono.error(new BusinessException(ErrorCode.TOOL_EXECUTION_FAILED,
                        "Tool 입력 파싱 실패: " + e.getMessage()));
            }
        });
    }

    private Map<String, Object> parseInput(String inputJson) {
        if (inputJson == null || inputJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(inputJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn("JSON 파싱 실패, 빈 Map 반환: {}", e.getMessage());
            return Map.of();
        }
    }

    /**
     * Tool 실행 결과
     */
    public record ToolExecutionResult(
            String toolName,
            Object result,
            long executionTimeMs
    ) {}
}
