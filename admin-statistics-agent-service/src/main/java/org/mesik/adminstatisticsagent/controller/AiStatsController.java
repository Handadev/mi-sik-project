package org.mesik.adminstatisticsagent.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.AiStatsRequest;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.dto.ApiResponse;
import org.mesik.adminstatisticsagent.entity.QueryHistory;
import org.mesik.adminstatisticsagent.service.AiAgentService;
import org.mesik.adminstatisticsagent.service.QueryHistoryService;
import org.mesik.adminstatisticsagent.service.SuggestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * AI 통계 질의 API 컨트롤러
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai-stats")
@RequiredArgsConstructor
public class AiStatsController {

    private final AiAgentService aiAgentService;
    private final QueryHistoryService queryHistoryService;
    private final SuggestionService suggestionService;

    /**
     * 자연어 통계 질의 처리
     * POST /api/v1/ai-stats/query
     */
    @PostMapping("/query")
    public Mono<ResponseEntity<ApiResponse<AiStatsResponse>>> processQuery(
            @Valid @RequestBody AiStatsRequest request,
            @RequestHeader(value = "X-Admin-Id", defaultValue = "0") Long adminId
    ) {
        log.info("AI 통계 질의 요청: adminId={}, query={}", adminId, request.getQuery());

        return aiAgentService.processQuery(request.getQuery(), adminId)
                .flatMap(response -> queryHistoryService.saveQuery(response, adminId)
                        .thenReturn(response))
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)))
                .doOnSuccess(r -> log.info("AI 통계 질의 완료: adminId={}", adminId))
                .doOnError(e -> log.error("AI 통계 질의 실패: adminId={}", adminId, e));
    }

    /**
     * 질의 결과 조회
     * GET /api/v1/ai-stats/query/{queryId}
     */
    @GetMapping("/query/{queryId}")
    public Mono<ResponseEntity<ApiResponse<QueryHistory>>> getQueryResult(
            @PathVariable String queryId
    ) {
        log.info("질의 결과 조회: queryId={}", queryId);

        return queryHistoryService.findByQueryId(queryId)
                .map(history -> ResponseEntity.ok(ApiResponse.success(history)))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * 추천 질문 목록 조회
     * GET /api/v1/ai-stats/suggestions
     */
    @GetMapping("/suggestions")
    public Mono<ResponseEntity<ApiResponse<List<String>>>> getSuggestions(
            @RequestHeader(value = "X-Admin-Id", defaultValue = "0") Long adminId,
            @RequestParam(defaultValue = "8") int limit
    ) {
        log.info("추천 질문 조회: adminId={}, limit={}", adminId, limit);

        return suggestionService.getSuggestions(adminId, limit)
                .map(suggestions -> ResponseEntity.ok(ApiResponse.success(suggestions)));
    }

    /**
     * 질의 히스토리 조회
     * GET /api/v1/ai-stats/history
     */
    @GetMapping("/history")
    public Mono<ResponseEntity<ApiResponse<List<QueryHistory>>>> getHistory(
            @RequestHeader(value = "X-Admin-Id", defaultValue = "0") Long adminId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        log.info("질의 히스토리 조회: adminId={}, limit={}", adminId, limit);

        return queryHistoryService.getRecentHistoryByAdmin(adminId, limit)
                .collectList()
                .map(histories -> ResponseEntity.ok(ApiResponse.success(histories)));
    }
}
