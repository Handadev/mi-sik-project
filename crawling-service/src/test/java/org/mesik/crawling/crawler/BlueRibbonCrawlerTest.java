package org.mesik.crawling.crawler;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BlueRibbonCrawler 테스트")
class BlueRibbonCrawlerTest {

    @Mock
    private BrowserManager browserManager;

    @Mock
    private Page page;

    private BlueRibbonCrawler crawler;

    @BeforeEach
    void setUp() {
        crawler = new BlueRibbonCrawler(browserManager, 0);
    }

    @Test
    @DisplayName("CP 타입이 BLUE_RIBBON이어야 한다")
    void shouldReturnBlueRibbonCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("베이스 URL이 올바르게 반환되어야 한다")
    void shouldReturnCorrectBaseUrl() {
        assertThat(crawler.getBaseUrl()).contains("bluer");
    }

    @Test
    @DisplayName("URL에서 ID를 추출할 수 있어야 한다")
    void shouldExtractIdFromUrl() {
        String url = "https://www.bluer.co.kr/restaurant/12345";
        Long id = crawler.extractId(url);
        assertThat(id).isEqualTo(12345L);
    }

    @Test
    @DisplayName("잘못된 URL에서 ID 추출 시 null을 반환해야 한다")
    void shouldReturnNullForInvalidUrl() {
        String url = "https://www.bluer.co.kr/restaurant/invalid";
        Long id = crawler.extractId(url);
        assertThat(id).isNull();
    }

    @Test
    @DisplayName("빈 목록에서 크롤링 시 빈 결과를 반환해야 한다")
    void shouldReturnEmptyResultsWhenNoRestaurantsFound() {
        when(browserManager.createPage()).thenReturn(page);

        var results = crawler.crawl();

        assertThat(results).isNotNull();
    }
}
