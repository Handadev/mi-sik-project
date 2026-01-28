package org.mesik.adminstatisticsagent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.adminstatisticsagent.dto.AiStatsResponse.ChartSpec;
import org.mesik.adminstatisticsagent.dto.tool.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ChartSpecConverterTest {

    private ChartSpecConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ChartSpecConverter();
    }

    @Test
    @DisplayName("RestaurantRankingResult를 Bar 차트로 변환할 수 있다")
    void shouldConvertRestaurantRankingToBarChart() {
        // given
        RestaurantRankingResult result = RestaurantRankingResult.builder()
                .rankingCriteria("reviewCount")
                .totalCount(3)
                .restaurants(List.of(
                        RestaurantRankingResult.RankedRestaurant.builder()
                                .rank(1).name("맛집1").reviewCount(100L).averageRating(4.5)
                                .build(),
                        RestaurantRankingResult.RankedRestaurant.builder()
                                .rank(2).name("맛집2").reviewCount(80L).averageRating(4.3)
                                .build(),
                        RestaurantRankingResult.RankedRestaurant.builder()
                                .rank(3).name("맛집3").reviewCount(60L).averageRating(4.1)
                                .build()
                ))
                .build();

        // when
        ChartSpec chartSpec = converter.convert("getRestaurantRanking", result);

        // then
        assertThat(chartSpec).isNotNull();
        assertThat(chartSpec.getChartType()).isEqualTo("bar");
        assertThat(chartSpec.getData().getLabels()).hasSize(3);
        assertThat(chartSpec.getData().getLabels()).containsExactly("맛집1", "맛집2", "맛집3");
    }

    @Test
    @DisplayName("TimeSeriesResult를 Line 차트로 변환할 수 있다")
    void shouldConvertTimeSeriesToLineChart() {
        // given
        TimeSeriesResult result = TimeSeriesResult.builder()
                .metric("newUsers")
                .period("month")
                .dataPoints(List.of(
                        TimeSeriesResult.DataPoint.builder().label("01/01").value(100L).build(),
                        TimeSeriesResult.DataPoint.builder().label("01/02").value(120L).build(),
                        TimeSeriesResult.DataPoint.builder().label("01/03").value(110L).build()
                ))
                .build();

        // when
        ChartSpec chartSpec = converter.convert("getTimeSeriesData", result);

        // then
        assertThat(chartSpec).isNotNull();
        assertThat(chartSpec.getChartType()).isEqualTo("line");
        assertThat(chartSpec.getData().getLabels()).hasSize(3);
        assertThat(chartSpec.getData().getDatasets()).hasSize(1);
    }

    @Test
    @DisplayName("CategoryDistResult를 Doughnut 차트로 변환할 수 있다")
    void shouldConvertCategoryDistributionToDoughnutChart() {
        // given
        CategoryDistResult result = CategoryDistResult.builder()
                .distributionType("foodCategory")
                .totalCount(100)
                .categories(List.of(
                        CategoryDistResult.CategoryItem.builder().name("한식").count(40L).percentage(40.0).build(),
                        CategoryDistResult.CategoryItem.builder().name("중식").count(30L).percentage(30.0).build(),
                        CategoryDistResult.CategoryItem.builder().name("일식").count(30L).percentage(30.0).build()
                ))
                .build();

        // when
        ChartSpec chartSpec = converter.convert("getCategoryDistribution", result);

        // then
        assertThat(chartSpec).isNotNull();
        assertThat(chartSpec.getChartType()).isEqualTo("doughnut");
        assertThat(chartSpec.getData().getLabels()).containsExactly("한식", "중식", "일식");
    }

    @Test
    @DisplayName("UserActivityResult를 Radar 차트로 변환할 수 있다")
    void shouldConvertUserActivityToRadarChart() {
        // given
        UserActivityResult result = UserActivityResult.builder()
                .activityType("all")
                .weeklyPattern(List.of(
                        UserActivityResult.DayOfWeekActivity.builder().dayOfWeek("월요일").activityCount(1000L).build(),
                        UserActivityResult.DayOfWeekActivity.builder().dayOfWeek("화요일").activityCount(1200L).build(),
                        UserActivityResult.DayOfWeekActivity.builder().dayOfWeek("수요일").activityCount(1100L).build()
                ))
                .build();

        // when
        ChartSpec chartSpec = converter.convert("getUserActivityStats", result);

        // then
        assertThat(chartSpec).isNotNull();
        assertThat(chartSpec.getChartType()).isEqualTo("radar");
        assertThat(chartSpec.getData().getLabels()).containsExactly("월요일", "화요일", "수요일");
    }

    @Test
    @DisplayName("null 결과에 대해 null을 반환한다")
    void shouldReturnNullForNullResult() {
        // when
        ChartSpec chartSpec = converter.convert("getRestaurantRanking", null);

        // then
        assertThat(chartSpec).isNull();
    }

    @Test
    @DisplayName("알 수 없는 Tool에 대해 null을 반환한다")
    void shouldReturnNullForUnknownTool() {
        // when
        ChartSpec chartSpec = converter.convert("unknownTool", "some result");

        // then
        assertThat(chartSpec).isNull();
    }

    @Test
    @DisplayName("SearchTrendsResult를 Bar 차트로 변환할 수 있다")
    void shouldConvertSearchTrendsToBarChart() {
        // given
        SearchTrendsResult result = SearchTrendsResult.builder()
                .period("week")
                .keywords(List.of(
                        SearchTrendsResult.KeywordTrend.builder()
                                .rank(1).keyword("맛집").searchCount(10000L).build(),
                        SearchTrendsResult.KeywordTrend.builder()
                                .rank(2).keyword("데이트").searchCount(8000L).build()
                ))
                .build();

        // when
        ChartSpec chartSpec = converter.convert("getSearchKeywordTrends", result);

        // then
        assertThat(chartSpec).isNotNull();
        assertThat(chartSpec.getChartType()).isEqualTo("bar");
        assertThat(chartSpec.getData().getLabels()).containsExactly("맛집", "데이트");
    }
}
