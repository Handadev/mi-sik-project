package org.mesik.adminstatisticsagent.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 검색어 트렌드 Tool 결과 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchTrendsResult {

    private String period;
    private List<KeywordTrend> keywords;
    private List<String> risingKeywords;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordTrend {
        private int rank;
        private String keyword;
        private long searchCount;
        private double changeRate;
        private String trend;
    }
}
