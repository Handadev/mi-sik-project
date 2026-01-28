package org.mesik.adminstatisticsagent.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.dto.AiStatsRequest;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse;
import org.mesik.adminstatisticsagent.dto.ApiResponse;
import org.mesik.adminstatisticsagent.entity.QueryHistory;
import org.mesik.adminstatisticsagent.service.AiAgentService;
import org.mesik.adminstatisticsagent.service.QueryHistoryService;
import org.mesik.adminstatisticsagent.service.SuggestionService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiStatsControllerTest {

    @Mock
    private AiAgentService aiAgentService;

    @Mock
    private QueryHistoryService queryHistoryService;

    @Mock
    private SuggestionService suggestionService;

    private AiStatsController controller;

    @BeforeEach
    void setUp() {
        controller = new AiStatsController(aiAgentService, queryHistoryService, suggestionService);
    }

    @Test
    @DisplayName("정상 질의를 처리하고 응답을 반환한다")
    void shouldProcessQuerySuccessfully() {
        // given
        String query = "리뷰 많은 음식점 10개 알려줘";
        Long adminId = 1L;
        AiStatsRequest request = new AiStatsRequest(query);

        AiStatsResponse response = AiStatsResponse.builder()
                .queryId("test-query-id")
                .query(query)
                .answer("리뷰가 많은 음식점 순위입니다.")
                .toolUsed("getRestaurantRanking")
                .processingTimeMs(1500L)
                .build();

        when(aiAgentService.processQuery(eq(query), eq(adminId)))
                .thenReturn(Mono.just(response));
        when(queryHistoryService.saveQuery(any(), eq(adminId)))
                .thenReturn(Mono.just(QueryHistory.builder().build()));

        // when
        Mono<ResponseEntity<ApiResponse<AiStatsResponse>>> result =
                controller.processQuery(request, adminId);

        // then
        StepVerifier.create(result)
                .assertNext(entity -> {
                    assertThat(entity.getStatusCode().is2xxSuccessful()).isTrue();
                    assertThat(entity.getBody()).isNotNull();
                    assertThat(entity.getBody().isSuccess()).isTrue();
                    assertThat(entity.getBody().getData().getQueryId()).isEqualTo("test-query-id");
                    assertThat(entity.getBody().getData().getAnswer()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("기본 adminId 값 0으로 처리할 수 있다")
    void shouldHandleDefaultAdminId() {
        // given
        String query = "테스트 질의";
        AiStatsRequest request = new AiStatsRequest(query);

        AiStatsResponse response = AiStatsResponse.builder()
                .queryId("query-id")
                .query(query)
                .answer("응답")
                .build();

        when(aiAgentService.processQuery(eq(query), eq(0L)))
                .thenReturn(Mono.just(response));
        when(queryHistoryService.saveQuery(any(), eq(0L)))
                .thenReturn(Mono.just(QueryHistory.builder().build()));

        // when
        Mono<ResponseEntity<ApiResponse<AiStatsResponse>>> result =
                controller.processQuery(request, 0L);

        // then
        StepVerifier.create(result)
                .assertNext(entity -> {
                    assertThat(entity.getBody()).isNotNull();
                    assertThat(entity.getBody().isSuccess()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("서비스 에러 발생 시 에러를 전파한다")
    void shouldPropagateServiceError() {
        // given
        String query = "테스트 질의";
        AiStatsRequest request = new AiStatsRequest(query);
        Long adminId = 1L;

        when(aiAgentService.processQuery(any(), any()))
                .thenReturn(Mono.error(new RuntimeException("Service error")));

        // when - saveQuery는 호출되지 않음 (aiAgentService에서 에러 발생)
        Mono<ResponseEntity<ApiResponse<AiStatsResponse>>> result =
                controller.processQuery(request, adminId);

        // then
        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof RuntimeException
                        && e.getMessage().contains("Service error"))
                .verify();
    }
}
