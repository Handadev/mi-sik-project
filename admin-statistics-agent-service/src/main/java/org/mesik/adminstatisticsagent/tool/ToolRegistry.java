package org.mesik.adminstatisticsagent.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 통계 Tool 레지스트리
 * 모든 StatisticsTool을 등록하고 이름으로 조회하는 기능 제공
 */
@Slf4j
@Component
public class ToolRegistry {

    private final Map<String, StatisticsTool> toolMap;

    public ToolRegistry(List<StatisticsTool> tools) {
        this.toolMap = tools.stream()
                .collect(Collectors.toMap(StatisticsTool::getName, Function.identity()));
        log.info("ToolRegistry 초기화 완료: {} 개의 Tool 등록됨", toolMap.size());
        toolMap.keySet().forEach(name -> log.debug("등록된 Tool: {}", name));
    }

    /**
     * Tool 이름으로 조회
     */
    public Optional<StatisticsTool> getTool(String name) {
        return Optional.ofNullable(toolMap.get(name));
    }

    /**
     * 모든 등록된 Tool 목록 반환
     */
    public List<StatisticsTool> getAllTools() {
        return List.copyOf(toolMap.values());
    }

    /**
     * 모든 Tool 이름 목록 반환
     */
    public List<String> getAllToolNames() {
        return List.copyOf(toolMap.keySet());
    }
}
