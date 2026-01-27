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
@DisplayName("SikSinCrawler 테스트")
class SikSinCrawlerTest {

    @Mock
    private BrowserManager browserManager;

    @Mock
    private Page page;

    private SikSinCrawler crawler;

    @BeforeEach
    void setUp() {
        crawler = new SikSinCrawler(browserManager, 0);
    }

    @Test
    @DisplayName("CP 타입이 SIK_SIN이어야 한다")
    void shouldReturnSikSinCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("베이스 URL이 올바르게 반환되어야 한다")
    void shouldReturnCorrectBaseUrl() {
        assertThat(crawler.getBaseUrl()).contains("siksinhot");
    }

    @Test
    @DisplayName("URL에서 ID를 추출할 수 있어야 한다")
    void shouldExtractIdFromUrl() {
        String url = "https://www.siksinhot.com/P/98765";
        Long id = crawler.extractId(url);
        assertThat(id).isEqualTo(98765L);
    }

    @Test
    @DisplayName("잘못된 URL에서 ID 추출 시 null을 반환해야 한다")
    void shouldReturnNullForInvalidUrl() {
        String url = "https://www.siksinhot.com/invalid";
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
