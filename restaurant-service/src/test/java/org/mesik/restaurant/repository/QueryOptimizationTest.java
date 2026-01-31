package org.mesik.restaurant.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.dto.response.RestaurantListWithCount;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MongoDB 쿼리 최적화 테스트")
class QueryOptimizationTest {

    @Test
    @DisplayName("RestaurantListWithCount DTO 생성 테스트")
    void restaurantListWithCount_creation() {
        // given & when
        RestaurantListWithCount result = RestaurantListWithCount.empty();

        // then
        assertThat(result.totalCount()).isEqualTo(0);
        assertThat(result.restaurants()).isEmpty();
    }

    @Test
    @DisplayName("RestaurantListWithCount.of() 팩토리 메서드 테스트")
    void restaurantListWithCount_of() {
        // given & when
        RestaurantListWithCount result = RestaurantListWithCount.of(java.util.List.of(), 100L);

        // then
        assertThat(result.totalCount()).isEqualTo(100);
        assertThat(result.restaurants()).isEmpty();
    }
}
