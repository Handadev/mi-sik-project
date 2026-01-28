package org.mesik.adminstatisticsagent.dto;

/**
 * 차트 타입 enum
 * Chart.js 호환 차트 유형 정의
 */
public enum ChartType {
    BAR("bar"),           // 막대 그래프 - 순위/비교
    LINE("line"),         // 선 그래프 - 시계열/추이
    PIE("pie"),           // 파이 그래프 - 비율/분포
    DOUGHNUT("doughnut"), // 도넛 그래프 - 비율/분포
    RADAR("radar");       // 레이더 그래프 - 다차원 비교

    private final String value;

    ChartType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Tool 유형에 따른 기본 차트 타입 반환
     */
    public static ChartType fromToolName(String toolName) {
        return switch (toolName) {
            case "getRestaurantRanking", "getSearchKeywordTrends" -> BAR;
            case "getReviewStats" -> BAR;
            case "getTimeSeriesData" -> LINE;
            case "getCategoryDistribution" -> DOUGHNUT;
            case "getUserActivityStats" -> RADAR;
            default -> BAR;
        };
    }
}
