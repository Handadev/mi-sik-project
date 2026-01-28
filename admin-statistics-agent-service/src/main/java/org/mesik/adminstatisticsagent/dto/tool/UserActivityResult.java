package org.mesik.adminstatisticsagent.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 사용자 활동 통계 Tool 결과 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityResult {

    private String activityType;
    private long totalUsers;
    private long activeUsers;
    private List<DayOfWeekActivity> weeklyPattern;
    private List<HourlyActivity> hourlyPattern;
    private Map<String, Long> activityByType;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayOfWeekActivity {
        private String dayOfWeek;
        private long activityCount;
        private double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HourlyActivity {
        private int hour;
        private long activityCount;
        private double percentage;
    }
}
