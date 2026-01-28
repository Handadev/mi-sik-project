package org.mesik.adminstatisticsagent.service;

import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import reactor.core.publisher.Mono;

/**
 * AI Agent 서비스 인터페이스
 * 자연어 통계 질의를 처리하고 Claude Tool Use를 통해 결과 반환
 */
public interface AiAgentService {

    /**
     * 자연어 통계 질의 처리
     * @param query 사용자 질의 (자연어)
     * @param adminId 관리자 ID (감사 로그용)
     * @return 통계 결과 (텍스트 + 차트 스펙)
     */
    Mono<AiStatsResponse> processQuery(String query, Long adminId);
}
