package org.mesik.adminstatisticsagent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 통계 질의 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiStatsResponse {

    private String queryId;
    private String query;
    private String answer;
    private ChartSpec chartSpec;
    private Object rawData;
    private String toolUsed;
    private long processingTimeMs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartSpec {
        private String chartType;
        private String title;
        private ChartData data;
        private Object options;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartData {
        private java.util.List<String> labels;
        private java.util.List<ChartDataset> datasets;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartDataset {
        private String label;
        private java.util.List<Number> data;
        private java.util.List<String> backgroundColor;
        private String borderColor;
    }
}
