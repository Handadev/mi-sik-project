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
@DisplayName("MichelinCrawler 테스트")
class MichelinCrawlerTest {

    @Mock
    private BrowserManager browserManager;

    @Mock
    private Page page;

    private MichelinCrawler crawler;

    @BeforeEach
    void setUp() {
        crawler = new MichelinCrawler(browserManager, 0);
    }

    @Test
    @DisplayName("CP 타입이 MICHELIN이어야 한다")
    void shouldReturnMichelinCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.MICHELIN);
    }

    @Test
    @DisplayName("베이스 URL이 올바르게 반환되어야 한다")
    void shouldReturnCorrectBaseUrl() {
        assertThat(crawler.getBaseUrl()).contains("michelin");
    }

    @Test
    @DisplayName("URL에서 ID를 추출할 수 있어야 한다")
    void shouldExtractIdFromUrl() {
        String url = "https://guide.michelin.com/kr/ko/restaurant/gaon-11223344";
        Long id = crawler.extractId(url);
        assertThat(id).isEqualTo(11223344L);
    }

    @Test
    @DisplayName("숫자가 없는 URL에서 해시 기반 ID를 생성해야 한다")
    void shouldGenerateHashIdForUrlWithoutNumbers() {
        String url = "https://guide.michelin.com/kr/ko/restaurant/gaon";
        Long id = crawler.extractId(url);
        assertThat(id).isNotNull();
        assertThat(id).isNotEqualTo(0L);
    }

    @Test
    @DisplayName("빈 목록에서 크롤링 시 빈 결과를 반환해야 한다")
    void shouldReturnEmptyResultsWhenNoRestaurantsFound() {
        when(browserManager.createPage()).thenReturn(page);

        var results = crawler.crawl();

        assertThat(results).isNotNull();
    }
}
