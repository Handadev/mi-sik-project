package org.mesik.adminstatisticsagent.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 음식점 순위 Tool 결과 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRankingResult {

    private List<RankedRestaurant> restaurants;
    private String rankingCriteria;
    private int totalCount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RankedRestaurant {
        private int rank;
        private String restaurantId;
        private String name;
        private String category;
        private double averageRating;
        private long reviewCount;
        private String province;
    }
}
