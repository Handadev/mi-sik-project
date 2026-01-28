package org.mesik.adminstatisticsagent.service;

import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartSpec;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartData;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartDataset;
import org.mesik.adminstatisticsagent.dto.tool.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tool 결과를 ChartSpec으로 변환
 */
@Slf4j
@Component
public class ChartSpecConverter {

    private static final List<String> BAR_COLORS = List.of(
            "#4F46E5", "#7C3AED", "#EC4899", "#F59E0B", "#10B981",
            "#3B82F6", "#8B5CF6", "#F97316", "#06B6D4", "#84CC16"
    );

    private static final List<String> PIE_COLORS = List.of(
            "#4F46E5", "#7C3AED", "#EC4899", "#F59E0B", "#10B981",
            "#3B82F6", "#8B5CF6", "#F97316", "#06B6D4", "#84CC16"
    );

    /**
     * Tool 실행 결과를 ChartSpec으로 변환
     */
    public ChartSpec convert(String toolName, Object result) {
        if (result == null) {
            return null;
        }

        log.debug("ChartSpec 변환 시작: toolName={}, resultType={}", toolName, result.getClass().getSimpleName());

        return switch (toolName) {
            case "getRestaurantRanking" -> convertRestaurantRanking((RestaurantRankingResult) result);
            case "getReviewStats" -> convertReviewStats((ReviewStatsResult) result);
            case "getTimeSeriesData" -> convertTimeSeries((TimeSeriesResult) result);
            case "getCategoryDistribution" -> convertCategoryDistribution((CategoryDistResult) result);
            case "getSearchKeywordTrends" -> convertSearchTrends((SearchTrendsResult) result);
            case "getUserActivityStats" -> convertUserActivity((UserActivityResult) result);
            default -> {
                log.warn("지원하지 않는 Tool: {}", toolName);
                yield null;
            }
        };
    }

    private ChartSpec convertRestaurantRanking(RestaurantRankingResult result) {
        List<String> labels = result.getRestaurants().stream()
                .map(RestaurantRankingResult.RankedRestaurant::getName)
                .toList();

        List<Number> data = result.getRestaurants().stream()
                .map(r -> result.getRankingCriteria().equals("rating")
                        ? r.getAverageRating()
                        : (Number) r.getReviewCount())
                .toList();

        String dataLabel = result.getRankingCriteria().equals("rating") ? "평균 평점" : "리뷰 수";

        return ChartSpec.builder()
                .chartType("bar")
                .title("음식점 순위 (" + translateCriteria(result.getRankingCriteria()) + ")")
                .data(ChartData.builder()
                        .labels(labels)
                        .datasets(List.of(ChartDataset.builder()
                                .label(dataLabel)
                                .data(data)
                                .backgroundColor(BAR_COLORS.subList(0, Math.min(labels.size(), BAR_COLORS.size())))
                                .build()))
                        .build())
                .options(Map.of(
                        "indexAxis", "y",
                        "responsive", true
                ))
                .build();
    }

    private ChartSpec convertReviewStats(ReviewStatsResult result) {
        List<String> labels = result.getCategoryStats().stream()
                .map(ReviewStatsResult.CategoryStats::getCategory)
                .toList();

        List<Number> ratingData = result.getCategoryStats().stream()
                .map(ReviewStatsResult.CategoryStats::getAverageRating)
                .collect(Collectors.toList());

        List<Number> countData = result.getCategoryStats().stream()
                .map(ReviewStatsResult.CategoryStats::getReviewCount)
                .collect(Collectors.toList());

        return ChartSpec.builder()
                .chartType("bar")
                .title("카테고리별 리뷰 통계")
                .data(ChartData.builder()
                        .labels(labels)
                        .datasets(List.of(
                                ChartDataset.builder()
                                        .label("평균 평점")
                                        .data(ratingData)
                                        .backgroundColor(List.of("#4F46E5"))
                                        .build(),
                                ChartDataset.builder()
                                        .label("리뷰 수")
                                        .data(countData)
                                        .backgroundColor(List.of("#10B981"))
                                        .build()
                        ))
                        .build())
                .options(Map.of("responsive", true))
                .build();
    }

    private ChartSpec convertTimeSeries(TimeSeriesResult result) {
        List<String> labels = result.getDataPoints().stream()
                .map(TimeSeriesResult.DataPoint::getLabel)
                .toList();

        List<Number> data = result.getDataPoints().stream()
                .map(TimeSeriesResult.DataPoint::getValue)
                .collect(Collectors.toList());

        return ChartSpec.builder()
                .chartType("line")
                .title(translateMetric(result.getMetric()) + " 추이")
                .data(ChartData.builder()
                        .labels(labels)
                        .datasets(List.of(ChartDataset.builder()
                                .label(translateMetric(result.getMetric()))
                                .data(data)
                                .borderColor("#4F46E5")
                                .backgroundColor(List.of("rgba(79, 70, 229, 0.1)"))
                                .build()))
                        .build())
                .options(Map.of(
                        "responsive", true,
                        "tension", 0.3
                ))
                .build();
    }

    private ChartSpec convertCategoryDistribution(CategoryDistResult result) {
        List<String> labels = result.getCategories().stream()
                .map(CategoryDistResult.CategoryItem::getName)
                .toList();

        List<Number> data = result.getCategories().stream()
                .map(CategoryDistResult.CategoryItem::getCount)
                .collect(Collectors.toList());

        return ChartSpec.builder()
                .chartType("doughnut")
                .title(translateDistributionType(result.getDistributionType()) + " 분포")
                .data(ChartData.builder()
                        .labels(labels)
                        .datasets(List.of(ChartDataset.builder()
                                .label("분포")
                                .data(data)
                                .backgroundColor(PIE_COLORS.subList(0, Math.min(labels.size(), PIE_COLORS.size())))
                                .build()))
                        .build())
                .options(Map.of("responsive", true))
                .build();
    }

    private ChartSpec convertSearchTrends(SearchTrendsResult result) {
        List<String> labels = result.getKeywords().stream()
                .map(SearchTrendsResult.KeywordTrend::getKeyword)
                .toList();

        List<Number> data = result.getKeywords().stream()
                .map(SearchTrendsResult.KeywordTrend::getSearchCount)
                .collect(Collectors.toList());

        return ChartSpec.builder()
                .chartType("bar")
                .title("인기 검색어 순위")
                .data(ChartData.builder()
                        .labels(labels)
                        .datasets(List.of(ChartDataset.builder()
                                .label("검색 수")
                                .data(data)
                                .backgroundColor(BAR_COLORS.subList(0, Math.min(labels.size(), BAR_COLORS.size())))
                                .build()))
                        .build())
                .options(Map.of(
                        "indexAxis", "y",
                        "responsive", true
                ))
                .build();
    }

    private ChartSpec convertUserActivity(UserActivityResult result) {
        if (result.getWeeklyPattern() != null && !result.getWeeklyPattern().isEmpty()) {
            List<String> labels = result.getWeeklyPattern().stream()
                    .map(UserActivityResult.DayOfWeekActivity::getDayOfWeek)
                    .toList();

            List<Number> data = result.getWeeklyPattern().stream()
                    .map(UserActivityResult.DayOfWeekActivity::getActivityCount)
                    .collect(Collectors.toList());

            return ChartSpec.builder()
                    .chartType("radar")
                    .title("요일별 활동 패턴")
                    .data(ChartData.builder()
                            .labels(labels)
                            .datasets(List.of(ChartDataset.builder()
                                    .label("활동량")
                                    .data(data)
                                    .borderColor("#4F46E5")
                                    .backgroundColor(List.of("rgba(79, 70, 229, 0.2)"))
                                    .build()))
                            .build())
                    .options(Map.of("responsive", true))
                    .build();
        }

        if (result.getHourlyPattern() != null && !result.getHourlyPattern().isEmpty()) {
            List<String> labels = result.getHourlyPattern().stream()
                    .map(h -> h.getHour() + "시")
                    .toList();

            List<Number> data = result.getHourlyPattern().stream()
                    .map(UserActivityResult.HourlyActivity::getActivityCount)
                    .collect(Collectors.toList());

            return ChartSpec.builder()
                    .chartType("line")
                    .title("시간대별 활동 패턴")
                    .data(ChartData.builder()
                            .labels(labels)
                            .datasets(List.of(ChartDataset.builder()
                                    .label("활동량")
                                    .data(data)
                                    .borderColor("#4F46E5")
                                    .backgroundColor(List.of("rgba(79, 70, 229, 0.1)"))
                                    .build()))
                            .build())
                    .options(Map.of("responsive", true))
                    .build();
        }

        return null;
    }

    private String translateCriteria(String criteria) {
        return switch (criteria) {
            case "reviewCount" -> "리뷰 수";
            case "rating" -> "평균 평점";
            case "recent" -> "최근 인기도";
            default -> criteria;
        };
    }

    private String translateMetric(String metric) {
        return switch (metric) {
            case "newUsers" -> "신규 가입자";
            case "reviews" -> "리뷰 작성";
            case "restaurants" -> "음식점 등록";
            default -> metric;
        };
    }

    private String translateDistributionType(String type) {
        return switch (type) {
            case "foodCategory" -> "음식 카테고리";
            case "province" -> "지역";
            case "priceRange" -> "가격대";
            default -> type;
        };
    }
}
