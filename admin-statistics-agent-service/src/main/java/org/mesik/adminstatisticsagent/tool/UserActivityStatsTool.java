package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.UserActivityResult;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 사용자 활동 통계 조회 Tool
 * 요일별/시간대별 활동 패턴, 활동 유형별 통계 등 조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserActivityStatsTool implements StatisticsTool {

    private static final String TOOL_NAME = "getUserActivityStats";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final UserGrpcClient userGrpcClient;

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "사용자 활동 통계를 조회합니다. 요일별/시간대별 활동 패턴, 리뷰 작성, 찜하기 등 활동 유형별 통계를 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode activityTypeProp = objectMapper.createObjectNode();
        activityTypeProp.put("type", "string");
        activityTypeProp.put("description", "조회할 활동 유형: review(리뷰 작성), bookmark(찜하기), search(검색), all(전체)");
        activityTypeProp.put("default", "all");
        activityTypeProp.putArray("enum").add("review").add("bookmark").add("search").add("all");
        properties.set("activityType", activityTypeProp);

        ObjectNode patternProp = objectMapper.createObjectNode();
        patternProp.put("type", "string");
        patternProp.put("description", "분석 패턴: weekly(요일별), hourly(시간대별), both(둘 다)");
        patternProp.put("default", "both");
        patternProp.putArray("enum").add("weekly").add("hourly").add("both");
        properties.set("pattern", patternProp);

        ObjectNode periodProp = objectMapper.createObjectNode();
        periodProp.put("type", "string");
        periodProp.put("description", "조회 기간: week(최근 1주), month(최근 1개월), quarter(최근 3개월)");
        periodProp.put("default", "month");
        properties.set("period", periodProp);

        schema.set("properties", properties);
        schema.putArray("required");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        String activityType = getStringParam(params, "activityType", "all");
        String pattern = getStringParam(params, "pattern", "both");
        String period = getStringParam(params, "period", "month");

        log.info("UserActivityStatsTool 실행: activityType={}, pattern={}, period={}",
                activityType, pattern, period);

        return Mono.fromCallable(() -> {
            List<UserActivityResult.DayOfWeekActivity> weeklyPattern = null;
            List<UserActivityResult.HourlyActivity> hourlyPattern = null;

            if (pattern.equals("weekly") || pattern.equals("both")) {
                weeklyPattern = generateWeeklyPattern();
            }
            if (pattern.equals("hourly") || pattern.equals("both")) {
                hourlyPattern = generateHourlyPattern();
            }

            return UserActivityResult.builder()
                    .activityType(activityType)
                    .totalUsers(50000L)
                    .activeUsers(12000L)
                    .weeklyPattern(weeklyPattern)
                    .hourlyPattern(hourlyPattern)
                    .activityByType(Map.of(
                            "review", 8500L,
                            "bookmark", 15000L,
                            "search", 45000L,
                            "view", 120000L
                    ))
                    .build();
        });
    }

    private List<UserActivityResult.DayOfWeekActivity> generateWeeklyPattern() {
        long total = 70000;
        return List.of(
                createDayActivity("월요일", 8000, total),
                createDayActivity("화요일", 9000, total),
                createDayActivity("수요일", 10000, total),
                createDayActivity("목요일", 9500, total),
                createDayActivity("금요일", 12000, total),
                createDayActivity("토요일", 13000, total),
                createDayActivity("일요일", 8500, total)
        );
    }

    private List<UserActivityResult.HourlyActivity> generateHourlyPattern() {
        List<UserActivityResult.HourlyActivity> hourlyPattern = List.of(
                createHourActivity(0, 1200),
                createHourActivity(1, 800),
                createHourActivity(2, 500),
                createHourActivity(3, 300),
                createHourActivity(4, 200),
                createHourActivity(5, 300),
                createHourActivity(6, 800),
                createHourActivity(7, 1500),
                createHourActivity(8, 2500),
                createHourActivity(9, 3000),
                createHourActivity(10, 3500),
                createHourActivity(11, 5000),
                createHourActivity(12, 8000),
                createHourActivity(13, 6000),
                createHourActivity(14, 4500),
                createHourActivity(15, 4000),
                createHourActivity(16, 4500),
                createHourActivity(17, 5500),
                createHourActivity(18, 7000),
                createHourActivity(19, 8500),
                createHourActivity(20, 7000),
                createHourActivity(21, 5500),
                createHourActivity(22, 4000),
                createHourActivity(23, 2500)
        );

        long total = hourlyPattern.stream()
                .mapToLong(UserActivityResult.HourlyActivity::getActivityCount)
                .sum();

        return hourlyPattern.stream()
                .map(h -> UserActivityResult.HourlyActivity.builder()
                        .hour(h.getHour())
                        .activityCount(h.getActivityCount())
                        .percentage(Math.round((h.getActivityCount() * 100.0 / total) * 10) / 10.0)
                        .build())
                .toList();
    }

    private UserActivityResult.DayOfWeekActivity createDayActivity(String day, long count, long total) {
        return UserActivityResult.DayOfWeekActivity.builder()
                .dayOfWeek(day)
                .activityCount(count)
                .percentage(Math.round((count * 100.0 / total) * 10) / 10.0)
                .build();
    }

    private UserActivityResult.HourlyActivity createHourActivity(int hour, long count) {
        return UserActivityResult.HourlyActivity.builder()
                .hour(hour)
                .activityCount(count)
                .percentage(0)
                .build();
    }

    private String getStringParam(Map<String, Object> params, String key, String defaultValue) {
        Object value = params.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
