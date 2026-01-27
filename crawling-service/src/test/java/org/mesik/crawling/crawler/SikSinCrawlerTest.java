package org.mesik.crawling.crawler;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SikSinCrawler 테스트")
class SikSinCrawlerTest {

    private static WireMockServer wireMockServer;

    @Mock
    private BrowserManager browserManager;

    @Mock
    private Page page;

    private SikSinCrawler crawler;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(wireMockConfig().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @BeforeEach
    void setUp() {
        wireMockServer.resetAll();
        WebClient webClient = WebClient.builder()
                .baseUrl(wireMockServer.baseUrl())
                .build();
        crawler = new SikSinCrawler(webClient, browserManager, wireMockServer.baseUrl(), "https://www.siksinhot.com");
    }

    @Test
    @DisplayName("CP 타입이 SIK_SIN이어야 한다")
    void shouldReturnSikSinCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("토큰 추출 실패 시 빈 결과 반환")
    void shouldReturnEmptyResultsWhenTokenExtractionFails() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn(null);

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("API 응답에서 식당 데이터를 파싱해야 한다")
    void shouldParseRestaurantDataFromApiResponse() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("test-token-12345");

        // 지역 목록 응답
        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .withHeader("Siksinoauth", equalTo("test-token-12345"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": [
                                    {"upHpAreaId": 1, "upHpAreaNm": "서울"},
                                    {"upHpAreaId": 2, "upHpAreaNm": "부산"}
                                ]
                            }
                            """)));

        // 서울 지역 식당 목록
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("1"))
                .withQueryParam("idx", equalTo("0"))
                .withHeader("Siksinoauth", equalTo("test-token-12345"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "hpList": [
                                        {
                                            "hpIdx": 12345,
                                            "pname": "맛집",
                                            "addr": "서울 강남구 테헤란로 123",
                                            "addr2": "서울 강남구 테헤란로 123",
                                            "lat": 37.5665,
                                            "lng": 126.9780,
                                            "bestOrd": 3,
                                            "score": 4.5,
                                            "hpSchCateNm": "한식",
                                            "parkingYn": "Y",
                                            "valletYn": "N",
                                            "menu": [
                                                {"menuNm": "김치찌개", "price": 10000}
                                            ]
                                        }
                                    ],
                                    "totCnt": 1
                                }
                            }
                            """)));

        // 부산 지역 (빈 결과)
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("2"))
                .withQueryParam("idx", equalTo("0"))
                .withHeader("Siksinoauth", equalTo("test-token-12345"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "hpList": [],
                                    "totCnt": 0
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).success()).isTrue();
        assertThat(results.get(0).cpType()).isEqualTo(CpType.SIK_SIN);
        assertThat(results.get(0).cpId()).isEqualTo(12345L);
    }

    @Test
    @DisplayName("국외 지역은 필터링해야 한다")
    void shouldFilterOutForeignAreas() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("test-token");

        // 국외 지역 포함된 목록
        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": [
                                    {"upHpAreaId": 1, "upHpAreaNm": "서울"},
                                    {"upHpAreaId": 99, "upHpAreaNm": "일본"},
                                    {"upHpAreaId": 100, "upHpAreaNm": "해외"}
                                ]
                            }
                            """)));

        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {"hpList": [], "totCnt": 0}
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then: 국외 지역(일본, 해외)에 대한 API 호출이 없어야 함
        verify(0, getRequestedFor(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("99")));
        verify(0, getRequestedFor(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("100")));
    }

    @Test
    @DisplayName("여러 페이지의 데이터를 수집해야 한다")
    void shouldCrawlMultiplePages() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("test-token");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": [{"upHpAreaId": 1, "upHpAreaNm": "서울"}]
                            }
                            """)));

        // 첫 페이지: 30개
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("idx", equalTo("0"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createHpListResponse(30, 0, 35))));

        // 두 번째 페이지: 5개
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("idx", equalTo("30"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createHpListResponse(5, 30, 35))));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(35);
    }

    private String createHpListResponse(int count, int startIdx, int totalCount) {
        StringBuilder list = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) list.append(",");
            int idx = startIdx + i;
            list.append(String.format("""
                {
                    "hpIdx": %d,
                    "pname": "식당%d",
                    "addr": "서울",
                    "addr2": "서울",
                    "lat": 37.5,
                    "lng": 127.0,
                    "bestOrd": 1,
                    "score": 4.0,
                    "hpSchCateNm": "한식",
                    "parkingYn": "N",
                    "valletYn": "N",
                    "menu": []
                }
                """, idx, idx));
        }
        return String.format("""
            {
                "result": "SUCCESS",
                "data": {"hpList": [%s], "totCnt": %d}
            }
            """, list, totalCount);
    }
}
