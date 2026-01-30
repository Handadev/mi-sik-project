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
        // JSON.stringify로 전체 __INITIAL_STATE__ 객체 반환
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token-12345\"}");

        // 지역 목록 응답 (list 구조, bestCnt 포함)
        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .withHeader("Siksinoauth", equalTo("test-token-12345"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"upHpAreaId": 1, "upHpAreaNm": "서울", "bestCnt": 1},
                                        {"upHpAreaId": 2, "upHpAreaNm": "부산", "bestCnt": 0}
                                    ]
                                }
                            }
                            """)));

        // 서울 지역 식당 목록 (data.list, pid 사용)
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
                                    "list": [
                                        {
                                            "pid": 12345,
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
                                    ]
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
        assertThat(results.get(0).rawData().get("province")).isEqualTo("서울특별시");
    }

    @Test
    @DisplayName("제외 지역 ID(해외)는 필터링해야 한다")
    void shouldFilterOutExceptedAreaIds() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        // 제외 지역 ID 포함된 목록 (406: 일본, 407: 중국)
        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"upHpAreaId": 1, "upHpAreaNm": "서울", "bestCnt": 0},
                                        {"upHpAreaId": 406, "upHpAreaNm": "일본", "bestCnt": 10},
                                        {"upHpAreaId": 407, "upHpAreaNm": "중국", "bestCnt": 5}
                                    ]
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then: 제외 지역(일본, 중국)에 대한 API 호출이 없어야 함
        verify(0, getRequestedFor(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("406")));
        verify(0, getRequestedFor(urlPathEqualTo("/v1/hp"))
                .withQueryParam("upHpAreaId", equalTo("407")));
    }

    @Test
    @DisplayName("여러 페이지의 데이터를 수집해야 한다")
    void shouldCrawlMultiplePages() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [{"upHpAreaId": 1, "upHpAreaNm": "서울", "bestCnt": 35}]
                                }
                            }
                            """)));

        // 첫 페이지: 30개
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("idx", equalTo("0"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createListResponse(30, 0))));

        // 두 번째 페이지: 5개
        stubFor(get(urlPathEqualTo("/v1/hp"))
                .withQueryParam("idx", equalTo("30"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createListResponse(5, 30))));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(35);
    }

    @Test
    @DisplayName("주소에서 province를 추출하고 표준화해야 한다")
    void shouldExtractAndConvertProvince() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [{"upHpAreaId": 1, "upHpAreaNm": "테스트", "bestCnt": 3}]
                                }
                            }
                            """)));

        stubFor(get(urlPathEqualTo("/v1/hp"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"pid": 1, "pname": "식당1", "addr": "서울 강남구", "addr2": "서울 강남구", "lat": 37.5, "lng": 127.0, "menu": []},
                                        {"pid": 2, "pname": "식당2", "addr": "경기 수원시", "addr2": "경기 수원시", "lat": 37.3, "lng": 127.0, "menu": []},
                                        {"pid": 3, "pname": "식당3", "addr": "부산 해운대구", "addr2": "부산 해운대구", "lat": 35.1, "lng": 129.0, "menu": []}
                                    ]
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(3);
        assertThat(results.get(0).rawData().get("province")).isEqualTo("서울특별시");
        assertThat(results.get(1).rawData().get("province")).isEqualTo("경기도");
        assertThat(results.get(2).rawData().get("province")).isEqualTo("부산광역시");
    }

    @Test
    @DisplayName("유효하지 않은 province를 가진 식당은 필터링해야 한다")
    void shouldFilterOutInvalidProvince() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [{"upHpAreaId": 1, "upHpAreaNm": "테스트", "bestCnt": 2}]
                                }
                            }
                            """)));

        stubFor(get(urlPathEqualTo("/v1/hp"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"pid": 1, "pname": "유효한식당", "addr": "서울 강남구", "addr2": "서울 강남구", "lat": 37.5, "lng": 127.0, "menu": []},
                                        {"pid": 2, "pname": "해외식당", "addr": "도쿄 시부야구", "addr2": "도쿄 시부야구", "lat": 35.6, "lng": 139.7, "menu": []}
                                    ]
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then: 유효하지 않은 province("도쿄")를 가진 식당은 제외
        assertThat(results).hasSize(1);
        assertThat(results.get(0).rawData().get("pname")).isEqualTo("유효한식당");
    }

    @Test
    @DisplayName("bestCnt가 0인 지역은 스킵해야 한다")
    void shouldSkipAreaWithZeroBestCnt() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"upHpAreaId": 1, "upHpAreaNm": "서울", "bestCnt": 0},
                                        {"upHpAreaId": 2, "upHpAreaNm": "부산", "bestCnt": 0}
                                    ]
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then: bestCnt가 0인 지역은 API 호출하지 않음
        verify(0, getRequestedFor(urlPathEqualTo("/v1/hp")));
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("addr2가 없으면 addr에서 province를 추출해야 한다")
    void shouldExtractProvinceFromAddrWhenAddr2IsNull() {
        // given
        when(browserManager.createPage()).thenReturn(page);
        when(page.evaluate(anyString())).thenReturn("{\"token\":\"test-token\"}");

        stubFor(get(urlPathEqualTo("/v1/hp/area"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [{"upHpAreaId": 1, "upHpAreaNm": "테스트", "bestCnt": 1}]
                                }
                            }
                            """)));

        stubFor(get(urlPathEqualTo("/v1/hp"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "result": "SUCCESS",
                                "data": {
                                    "list": [
                                        {"pid": 1, "pname": "식당", "addr": "인천 남동구", "addr2": null, "lat": 37.4, "lng": 126.7, "menu": []}
                                    ]
                                }
                            }
                            """)));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).rawData().get("province")).isEqualTo("인천광역시");
    }

    private String createListResponse(int count, int startIdx) {
        StringBuilder list = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) list.append(",");
            int idx = startIdx + i;
            list.append(String.format("""
                {
                    "pid": %d,
                    "pname": "식당%d",
                    "addr": "서울 강남구",
                    "addr2": "서울 강남구",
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
                "data": {"list": [%s]}
            }
            """, list);
    }
}
