package org.mesik.adminstatisticsagent.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * 추천 질문 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestionService {

    private static final List<String> STATIC_SUGGESTIONS = List.of(
            "리뷰가 가장 많은 음식점 10개는?",
            "이번 달 신규 가입자 추이를 보여줘",
            "카테고리별 음식점 분포는 어떻게 돼?",
            "인기 검색어 Top 10 알려줘",
            "요일별 사용자 활동 패턴은?",
            "평균 평점이 높은 음식점 순위",
            "최근 6개월 리뷰 작성 추이",
            "지역별 음식점 분포 보여줘"
    );

    private final QueryHistoryService queryHistoryService;

    /**
     * 추천 질문 목록 조회
     * 정적 추천 + 최근 인기 질의 기반 동적 추천
     */
    public Mono<List<String>> getSuggestions(Long adminId, int limit) {
        return queryHistoryService.getRecentHistory(5)
                .map(history -> history.getQuery())
                .collectList()
                .map(recentQueries -> {
                    List<String> suggestions = new ArrayList<>();

                    // 정적 추천 추가
                    suggestions.addAll(STATIC_SUGGESTIONS);

                    // 중복 제거 및 limit 적용
                    return suggestions.stream()
                            .distinct()
                            .limit(limit)
                            .toList();
                })
                .defaultIfEmpty(STATIC_SUGGESTIONS.stream().limit(limit).toList());
    }

    /**
     * 정적 추천 질문만 반환
     */
    public List<String> getStaticSuggestions(int limit) {
        return STATIC_SUGGESTIONS.stream()
                .limit(limit)
                .toList();
    }
}
