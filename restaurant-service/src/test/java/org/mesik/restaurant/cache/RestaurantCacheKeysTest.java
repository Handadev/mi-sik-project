package org.mesik.restaurant.cache;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RestaurantCacheKeys 테스트")
class RestaurantCacheKeysTest {

    @Test
    @DisplayName("레스토랑 상세 캐시 키 생성 - 정상")
    void restaurantDetail_validId_returnsFormattedKey() {
        String restaurantId = "rest-123";

        String result = RestaurantCacheKeys.restaurantDetail(restaurantId);

        assertThat(result).isEqualTo("restaurant:rest-123");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("레스토랑 상세 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void restaurantDetail_nullOrEmpty_throwsException(String restaurantId) {
        assertThatThrownBy(() -> RestaurantCacheKeys.restaurantDetail(restaurantId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Restaurant ID");
    }

    @Test
    @DisplayName("H3 기반 지역별 캐시 키 생성 - 정상")
    void h3Region_validH3Index_returnsFormattedKey() {
        String h3Index = "8830e1d9edfffff";

        String result = RestaurantCacheKeys.h3Region(h3Index);

        assertThat(result).isEqualTo("restaurant:h3:8830e1d9edfffff");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("H3 기반 지역별 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void h3Region_nullOrEmpty_throwsException(String h3Index) {
        assertThatThrownBy(() -> RestaurantCacheKeys.h3Region(h3Index))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("H3 index");
    }

    @Test
    @DisplayName("인기 레스토랑 캐시 키 생성 - 정상")
    void popularByCategory_validCategory_returnsFormattedKey() {
        String category = "한식";

        String result = RestaurantCacheKeys.popularByCategory(category);

        assertThat(result).isEqualTo("restaurant:popular:한식");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("인기 레스토랑 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void popularByCategory_nullOrEmpty_throwsException(String category) {
        assertThatThrownBy(() -> RestaurantCacheKeys.popularByCategory(category))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Category");
    }

    @Test
    @DisplayName("검색 결과 캐시 키 생성 - 정상")
    void searchResult_validQuery_returnsFormattedKey() {
        String queryHash = "abc123";

        String result = RestaurantCacheKeys.searchResult(queryHash);

        assertThat(result).isEqualTo("restaurant:search:abc123");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("검색 결과 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void searchResult_nullOrEmpty_throwsException(String queryHash) {
        assertThatThrownBy(() -> RestaurantCacheKeys.searchResult(queryHash))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Query hash");
    }

    @Test
    @DisplayName("TTL 키 접두사 확인")
    void ttlPrefix_returnsCorrectPrefix() {
        assertThat(RestaurantCacheKeys.TTL_PREFIX).isEqualTo("restaurant:");
    }

    @Test
    @DisplayName("H3 지역 + 페이지 캐시 키 생성 - 정상")
    void h3RegionWithPage_validInputs_returnsFormattedKey() {
        String h3Index = "8730e1d9edfffff";
        int page = 0;

        String result = RestaurantCacheKeys.h3RegionWithPage(h3Index, page);

        assertThat(result).isEqualTo("restaurant:h3:8730e1d9edfffff:page:0");
    }

    @Test
    @DisplayName("H3 지역 + 페이지 캐시 키 생성 - 다른 페이지")
    void h3RegionWithPage_differentPage_returnsCorrectKey() {
        String h3Index = "8730e1d9edfffff";
        int page = 5;

        String result = RestaurantCacheKeys.h3RegionWithPage(h3Index, page);

        assertThat(result).isEqualTo("restaurant:h3:8730e1d9edfffff:page:5");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("H3 지역 + 페이지 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void h3RegionWithPage_nullOrEmptyH3Index_throwsException(String h3Index) {
        assertThatThrownBy(() -> RestaurantCacheKeys.h3RegionWithPage(h3Index, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("H3 index");
    }

    @Test
    @DisplayName("H3 지역 + 페이지 캐시 키 생성 - 음수 페이지면 예외")
    void h3RegionWithPage_negativePage_throwsException() {
        assertThatThrownBy(() -> RestaurantCacheKeys.h3RegionWithPage("8730e1d9edfffff", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page");
    }

    @Test
    @DisplayName("H3 지역 패턴 생성 - 정상")
    void h3RegionPattern_validH3Index_returnsPattern() {
        String h3Index = "8730e1d9edfffff";

        String result = RestaurantCacheKeys.h3RegionPattern(h3Index);

        assertThat(result).isEqualTo("restaurant:h3:8730e1d9edfffff:*");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("H3 지역 패턴 생성 - null 또는 빈 문자열이면 예외")
    void h3RegionPattern_nullOrEmpty_throwsException(String h3Index) {
        assertThatThrownBy(() -> RestaurantCacheKeys.h3RegionPattern(h3Index))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("H3 index");
    }
}
