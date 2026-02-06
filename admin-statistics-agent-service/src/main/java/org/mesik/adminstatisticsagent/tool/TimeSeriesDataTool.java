package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.tool.TimeSeriesResult;
import org.mesik.adminstatisticsagent.grpc.RestaurantGrpcClient;
import org.mesik.adminstatisticsagent.grpc.ReviewGrpcClient;
import org.mesik.adminstatisticsagent.grpc.UserGrpcClient;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 시계열 데이터 조회 Tool
 * 신규 가입자, 리뷰 작성, 음식점 등록 등의 시간별 추이 조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TimeSeriesDataTool implements StatisticsTool {

    private final UserGrpcClient userGrpcClient;
    private final ReviewGrpcClient reviewGrpcClient;
    private final RestaurantGrpcClient restaurantGrpcClient;

    private static final String TOOL_NAME = "getTimeSeriesData";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return "시계열 데이터를 조회합니다. 신규 가입자 추이, 리뷰 작성 추이, 음식점 등록 추이 등 시간에 따른 변화를 확인할 수 있습니다.";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        ObjectNode metricProp = objectMapper.createObjectNode();
        metricProp.put("type", "string");
        metricProp.put("description", "조회할 지표: newUsers(신규 가입자), reviews(리뷰 작성), restaurants(음식점 등록)");
        metricProp.putArray("enum").add("newUsers").add("reviews").add("restaurants");
        properties.set("metric", metricProp);

        ObjectNode periodProp = objectMapper.createObjectNode();
        periodProp.put("type", "string");
        periodProp.put("description", "조회 기간: week(최근 7일), month(최근 30일), quarter(최근 3개월), halfYear(최근 6개월), year(최근 1년)");
        periodProp.put("default", "month");
        periodProp.putArray("enum").add("week").add("month").add("quarter").add("halfYear").add("year");
        properties.set("period", periodProp);

        ObjectNode intervalProp = objectMapper.createObjectNode();
        intervalProp.put("type", "string");
        intervalProp.put("description", "데이터 간격: day(일별), week(주별), month(월별)");
        intervalProp.put("default", "day");
        intervalProp.putArray("enum").add("day").add("week").add("month");
        properties.set("interval", intervalProp);

        schema.set("properties", properties);
        schema.putArray("required").add("metric");

        return schema;
    }

    @Override
    public Mono<Object> execute(Map<String, Object> params) {
        String metric = getStringParam(params, "metric", "newUsers");
        String period = getStringParam(params, "period", "month");
        String interval = getStringParam(params, "interval", "day");

        log.info("TimeSeriesDataTool 실행: metric={}, period={}, interval={}", metric, period, interval);

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = calculateStartDate(endDate, period);
        String grpcInterval = interval.toUpperCase();

        Mono<DateRangeCountResponse> responseMono = switch (metric) {
            case "newUsers" -> userGrpcClient.getUserCountByDateRange(startDate.toString(), endDate.toString(), grpcInterval);
            case "reviews" -> reviewGrpcClient.getReviewCountByDateRange(startDate.toString(), endDate.toString(), grpcInterval);
            case "restaurants" -> restaurantGrpcClient.getRestaurantCountByDateRange(startDate.toString(), endDate.toString(), grpcInterval);
            default -> Mono.error(new IllegalArgumentException("Unknown metric: " + metric));
        };

        return responseMono.map(response -> {
            List<TimeSeriesResult.DataPoint> dataPoints = new ArrayList<>();
            long prevValue = 0;
            for (var dateCount : response.getCountsList()) {
                long value = dateCount.getCount();
                double changeRate = prevValue > 0 ? ((value - prevValue) / (double) prevValue * 100) : 0;
                dataPoints.add(TimeSeriesResult.DataPoint.builder()
                        .label(dateCount.getDate())
                        .value(value)
                        .changeRate(Math.round(changeRate * 10) / 10.0)
                        .build());
                prevValue = value;
            }

            double avgGrowthRate = calculateAverageGrowthRate(dataPoints);

            return (Object) TimeSeriesResult.builder()
                    .metric(metric)
                    .period(period)
                    .dataPoints(dataPoints)
                    .trend(TimeSeriesResult.TrendInfo.builder()
                            .direction(avgGrowthRate > 0 ? "up" : avgGrowthRate < 0 ? "down" : "stable")
                            .averageGrowthRate(avgGrowthRate)
                            .total(response.getTotalCount())
                            .build())
                    .build();
        });
    }

    private LocalDate calculateStartDate(LocalDate endDate, String period) {
        return switch (period) {
            case "week" -> endDate.minusWeeks(1);
            case "quarter" -> endDate.minusMonths(3);
            case "halfYear" -> endDate.minusMonths(6);
            case "year" -> endDate.minusYears(1);
            default -> endDate.minusMonths(1); // month
        };
    }

    private double calculateAverageGrowthRate(List<TimeSeriesResult.DataPoint> dataPoints) {
        if (dataPoints.size() < 2) return 0;
        double sumRate = dataPoints.stream()
                .skip(1)
                .mapToDouble(TimeSeriesResult.DataPoint::getChangeRate)
                .sum();
        return Math.round((sumRate / (dataPoints.size() - 1)) * 10) / 10.0;
    }

    private String getStringParam(Map<String, Object> params, String key, String defaultValue) {
        Object value = params.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
