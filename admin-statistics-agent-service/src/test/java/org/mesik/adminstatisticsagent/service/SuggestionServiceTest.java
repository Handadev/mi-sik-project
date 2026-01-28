package org.mesik.adminstatisticsagent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.entity.QueryHistory;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuggestionServiceTest {

    @Mock
    private QueryHistoryService queryHistoryService;

    private SuggestionService suggestionService;

    @BeforeEach
    void setUp() {
        suggestionService = new SuggestionService(queryHistoryService);
    }

    @Test
    @DisplayName("정적 추천 질문 목록을 반환한다")
    void shouldReturnStaticSuggestions() {
        // when
        List<String> suggestions = suggestionService.getStaticSuggestions(5);

        // then
        assertThat(suggestions).hasSize(5);
        assertThat(suggestions).allMatch(s -> !s.isBlank());
    }

    @Test
    @DisplayName("추천 질문 목록을 조회할 수 있다")
    void shouldGetSuggestions() {
        // given
        when(queryHistoryService.getRecentHistory(anyInt()))
                .thenReturn(Flux.empty());

        // when & then
        StepVerifier.create(suggestionService.getSuggestions(1L, 8))
                .assertNext(suggestions -> {
                    assertThat(suggestions).isNotEmpty();
                    assertThat(suggestions.size()).isLessThanOrEqualTo(8);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("limit 파라미터에 따라 결과 수를 제한한다")
    void shouldLimitResults() {
        // given
        when(queryHistoryService.getRecentHistory(anyInt()))
                .thenReturn(Flux.empty());

        // when & then
        StepVerifier.create(suggestionService.getSuggestions(1L, 3))
                .assertNext(suggestions -> {
                    assertThat(suggestions).hasSize(3);
                })
                .verifyComplete();
    }
}
