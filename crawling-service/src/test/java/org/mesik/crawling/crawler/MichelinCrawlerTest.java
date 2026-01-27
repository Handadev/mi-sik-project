package org.mesik.crawling.crawler;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MichelinCrawler 테스트")
class MichelinCrawlerTest {

    @Mock
    private BrowserManager browserManager;

    @Mock
    private Page page;

    @Mock
    private Response response;

    private MichelinCrawler crawler;

    @BeforeEach
    void setUp() {
        crawler = new MichelinCrawler(browserManager, "https://guide.michelin.com");
    }

    @Test
    @DisplayName("CP 타입이 MICHELIN이어야 한다")
    void shouldReturnMichelinCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.MICHELIN);
    }

    @Test
    @DisplayName("Algolia API 응답에서 식당 데이터를 파싱해야 한다")
    void shouldParseRestaurantDataFromAlgoliaResponse() {
        // given
        when(browserManager.createPage()).thenReturn(page);

        String algoliaResponse = """
            {
                "results": [{
                    "hits": [
                        {
                            "objectID": "kr-12345",
                            "name": "가온",
                            "_geoloc": {"lat": 37.5172, "lng": 127.0473},
                            "city": {"name": "Seoul"},
                            "country": {"code": "KR"},
                            "cuisines": [{"label": "Korean contemporary"}],
                            "michelin_award": "THREE_STAR",
                            "green_star": "1",
                            "url": "/kr/ko/restaurant/gaon"
                        }
                    ],
                    "nbHits": 1,
                    "nbPages": 1
                }]
            }
            """;

        // response interception 설정
        setupResponseInterception(algoliaResponse);

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).success()).isTrue();
        assertThat(results.get(0).cpType()).isEqualTo(CpType.MICHELIN);
    }

    @Test
    @DisplayName("한국 외 식당은 필터링해야 한다")
    void shouldFilterOutNonKoreanRestaurants() {
        // given
        when(browserManager.createPage()).thenReturn(page);

        String algoliaResponse = """
            {
                "results": [{
                    "hits": [
                        {
                            "objectID": "kr-12345",
                            "name": "가온",
                            "_geoloc": {"lat": 37.5172, "lng": 127.0473},
                            "city": {"name": "Seoul"},
                            "country": {"code": "KR"},
                            "cuisines": [{"label": "Korean"}],
                            "michelin_award": "THREE_STAR"
                        },
                        {
                            "objectID": "jp-67890",
                            "name": "Sushi Restaurant",
                            "_geoloc": {"lat": 35.6762, "lng": 139.6503},
                            "city": {"name": "Tokyo"},
                            "country": {"code": "JP"},
                            "cuisines": [{"label": "Japanese"}],
                            "michelin_award": "ONE_STAR"
                        }
                    ],
                    "nbHits": 2,
                    "nbPages": 1
                }]
            }
            """;

        setupResponseInterception(algoliaResponse);

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).cpId()).isNotNull();
    }

    @Test
    @DisplayName("빈 응답 시 빈 결과 반환")
    void shouldReturnEmptyResultsWhenNoData() {
        // given
        when(browserManager.createPage()).thenReturn(page);

        String algoliaResponse = """
            {
                "results": [{
                    "hits": [],
                    "nbHits": 0,
                    "nbPages": 0
                }]
            }
            """;

        setupResponseInterception(algoliaResponse);

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("여러 페이지의 데이터를 수집해야 한다")
    void shouldCrawlMultiplePages() {
        // given
        when(browserManager.createPage()).thenReturn(page);

        // 첫 페이지
        String page1Response = createAlgoliaResponse(20, 0, 35);
        // 두 번째 페이지
        String page2Response = createAlgoliaResponse(15, 1, 35);

        // 여러 페이지에 대한 응답 설정
        doAnswer(invocation -> {
            Consumer<Response> callback = invocation.getArgument(0);
            // 시뮬레이션: 첫 페이지 응답
            when(response.url()).thenReturn("https://algolia.net/1/indexes/*/queries");
            when(response.text()).thenReturn(page1Response);
            callback.accept(response);
            return null;
        }).doAnswer(invocation -> {
            Consumer<Response> callback = invocation.getArgument(0);
            when(response.text()).thenReturn(page2Response);
            callback.accept(response);
            return null;
        }).when(page).onResponse(any());

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results.size()).isGreaterThanOrEqualTo(1);
    }

    @SuppressWarnings("unchecked")
    private void setupResponseInterception(String responseBody) {
        doAnswer(invocation -> {
            Consumer<Response> callback = invocation.getArgument(0);
            when(response.url()).thenReturn("https://algolia.net/1/indexes/*/queries");
            when(response.text()).thenReturn(responseBody);
            callback.accept(response);
            return null;
        }).when(page).onResponse(any());
    }

    private String createAlgoliaResponse(int count, int pageNum, int totalHits) {
        StringBuilder hits = new StringBuilder();
        int startId = pageNum * 20;
        for (int i = 0; i < count; i++) {
            if (i > 0) hits.append(",");
            hits.append(String.format("""
                {
                    "objectID": "kr-%d",
                    "name": "Restaurant %d",
                    "_geoloc": {"lat": 37.5, "lng": 127.0},
                    "city": {"name": "Seoul"},
                    "country": {"code": "KR"},
                    "cuisines": [{"label": "Korean"}],
                    "michelin_award": "ONE_STAR"
                }
                """, startId + i, startId + i));
        }

        int totalPages = (int) Math.ceil((double) totalHits / 20);
        return String.format("""
            {
                "results": [{
                    "hits": [%s],
                    "nbHits": %d,
                    "nbPages": %d,
                    "page": %d
                }]
            }
            """, hits, totalHits, totalPages, pageNum);
    }
}
