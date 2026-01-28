package org.mesik.adminstatisticsagent.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 시계열 데이터 Tool 결과 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSeriesResult {

    private String metric;
    private String period;
    private List<DataPoint> dataPoints;
    private TrendInfo trend;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataPoint {
        private String label;
        private long value;
        private double changeRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendInfo {
        private String direction;
        private double averageGrowthRate;
        private long total;
    }
}
