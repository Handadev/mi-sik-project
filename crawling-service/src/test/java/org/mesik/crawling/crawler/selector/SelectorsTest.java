package org.mesik.crawling.crawler.selector;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("셀렉터 상수 클래스 테스트")
class SelectorsTest {

    @Nested
    @DisplayName("BlueRibbonSelectors 테스트")
    class BlueRibbonSelectorsTest {

        @Test
        @DisplayName("BASE_URL이 올바르게 정의되어야 한다")
        void shouldHaveValidBaseUrl() {
            assertThat(BlueRibbonSelectors.BASE_URL).startsWith("https://");
            assertThat(BlueRibbonSelectors.LIST_URL).startsWith(BlueRibbonSelectors.BASE_URL);
        }

        @Test
        @DisplayName("필수 셀렉터가 정의되어야 한다")
        void shouldHaveRequiredSelectors() {
            assertThat(BlueRibbonSelectors.RESTAURANT_NAME).isNotBlank();
            assertThat(BlueRibbonSelectors.ADDRESS).isNotBlank();
            assertThat(BlueRibbonSelectors.RIBBON_TYPE).isNotBlank();
        }

        @Test
        @DisplayName("리본 타입 상수가 정의되어야 한다")
        void shouldHaveRibbonTypes() {
            assertThat(BlueRibbonSelectors.RIBBON_ONE).isNotBlank();
            assertThat(BlueRibbonSelectors.RIBBON_TWO).isNotBlank();
            assertThat(BlueRibbonSelectors.RIBBON_THREE).isNotBlank();
        }
    }

    @Nested
    @DisplayName("SikSinSelectors 테스트")
    class SikSinSelectorsTest {

        @Test
        @DisplayName("BASE_URL이 올바르게 정의되어야 한다")
        void shouldHaveValidBaseUrl() {
            assertThat(SikSinSelectors.BASE_URL).startsWith("https://");
            assertThat(SikSinSelectors.LIST_URL).startsWith(SikSinSelectors.BASE_URL);
        }

        @Test
        @DisplayName("필수 셀렉터가 정의되어야 한다")
        void shouldHaveRequiredSelectors() {
            assertThat(SikSinSelectors.RESTAURANT_NAME).isNotBlank();
            assertThat(SikSinSelectors.ADDRESS).isNotBlank();
            assertThat(SikSinSelectors.LATITUDE).isNotBlank();
            assertThat(SikSinSelectors.LONGITUDE).isNotBlank();
        }

        @Test
        @DisplayName("점수 범위가 올바르게 정의되어야 한다")
        void shouldHaveValidScoreRange() {
            assertThat(SikSinSelectors.SCORE_MIN).isEqualTo(1);
            assertThat(SikSinSelectors.SCORE_MAX).isEqualTo(3);
            assertThat(SikSinSelectors.SCORE_MIN).isLessThan(SikSinSelectors.SCORE_MAX);
        }

        @Test
        @DisplayName("메뉴 관련 셀렉터가 정의되어야 한다")
        void shouldHaveMenuSelectors() {
            assertThat(SikSinSelectors.MENU_LIST).isNotBlank();
            assertThat(SikSinSelectors.MENU_NAME).isNotBlank();
            assertThat(SikSinSelectors.MENU_PRICE).isNotBlank();
        }
    }

    @Nested
    @DisplayName("MichelinSelectors 테스트")
    class MichelinSelectorsTest {

        @Test
        @DisplayName("BASE_URL이 올바르게 정의되어야 한다")
        void shouldHaveValidBaseUrl() {
            assertThat(MichelinSelectors.BASE_URL).startsWith("https://");
            assertThat(MichelinSelectors.KOREA_URL).startsWith(MichelinSelectors.BASE_URL);
        }

        @Test
        @DisplayName("지역 URL이 정의되어야 한다")
        void shouldHaveRegionUrls() {
            assertThat(MichelinSelectors.SEOUL_URL).contains("seoul");
            assertThat(MichelinSelectors.BUSAN_URL).contains("busan");
        }

        @Test
        @DisplayName("필수 셀렉터가 정의되어야 한다")
        void shouldHaveRequiredSelectors() {
            assertThat(MichelinSelectors.RESTAURANT_NAME).isNotBlank();
            assertThat(MichelinSelectors.ADDRESS).isNotBlank();
            assertThat(MichelinSelectors.MICHELIN_AWARD).isNotBlank();
            assertThat(MichelinSelectors.GREEN_STAR).isNotBlank();
        }

        @Test
        @DisplayName("미슐랭 어워드 타입이 정의되어야 한다")
        void shouldHaveAwardTypes() {
            assertThat(MichelinSelectors.ONE_STAR).isNotBlank();
            assertThat(MichelinSelectors.TWO_STAR).isNotBlank();
            assertThat(MichelinSelectors.THREE_STAR).isNotBlank();
            assertThat(MichelinSelectors.BIB_GOURMAND).isNotBlank();
        }
    }
}
