package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * 통계 Tool 인터페이스
 * Claude Tool Use 기능과 연동하여 통계 데이터를 조회하는 Tool들의 기본 인터페이스
 */
public interface StatisticsTool {

    /**
     * Tool 이름 반환 (Claude API에서 사용)
     */
    String getName();

    /**
     * Tool 설명 반환 (Claude가 Tool 선택 시 참고)
     */
    String getDescription();

    /**
     * Tool 입력 스키마 반환 (JSON Schema 형식)
     */
    JsonNode getInputSchema();

    /**
     * Tool 실행
     * @param params Tool 파라미터 (Claude가 전달)
     * @return 실행 결과 (JSON 직렬화 가능한 객체)
     */
    Mono<Object> execute(Map<String, Object> params);
}
