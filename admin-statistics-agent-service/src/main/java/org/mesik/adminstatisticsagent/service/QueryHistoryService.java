package org.mesik.adminstatisticsagent.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.entity.QueryHistory;
import org.mesik.adminstatisticsagent.repository.QueryHistoryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * 질의 히스토리 관리 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QueryHistoryService {

    private final QueryHistoryRepository queryHistoryRepository;
    private final ObjectMapper objectMapper;

    /**
     * 질의 결과 저장
     */
    public Mono<QueryHistory> saveQuery(AiStatsResponse response, Long adminId) {
        String chartSpecJson = null;
        if (response.getChartSpec() != null) {
            try {
                chartSpecJson = objectMapper.writeValueAsString(response.getChartSpec());
            } catch (JsonProcessingException e) {
                log.warn("ChartSpec JSON 변환 실패: {}", e.getMessage());
            }
        }

        QueryHistory history = QueryHistory.builder()
                .queryId(response.getQueryId())
                .adminId(adminId)
                .query(response.getQuery())
                .answer(response.getAnswer())
                .toolUsed(response.getToolUsed())
                .chartSpec(chartSpecJson)
                .processingTimeMs(response.getProcessingTimeMs())
                .createdAt(LocalDateTime.now())
                .build();

        return queryHistoryRepository.save(history)
                .doOnSuccess(saved -> log.info("질의 히스토리 저장 완료: queryId={}", saved.getQueryId()))
                .doOnError(e -> log.error("질의 히스토리 저장 실패: {}", e.getMessage()));
    }

    /**
     * queryId로 히스토리 조회
     */
    public Mono<QueryHistory> findByQueryId(String queryId) {
        return queryHistoryRepository.findByQueryId(queryId);
    }

    /**
     * 관리자의 최근 질의 히스토리 조회
     */
    public Flux<QueryHistory> getRecentHistoryByAdmin(Long adminId, int limit) {
        return queryHistoryRepository.findRecentByAdminId(adminId, limit);
    }

    /**
     * 전체 최근 질의 히스토리 조회
     */
    public Flux<QueryHistory> getRecentHistory(int limit) {
        return queryHistoryRepository.findRecent(limit);
    }
}
