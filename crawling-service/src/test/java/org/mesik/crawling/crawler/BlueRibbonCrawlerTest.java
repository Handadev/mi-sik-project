package org.mesik.crawling.crawler;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.*;
import org.mesik.crawling.domain.CpType;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BlueRibbonCrawler 테스트")
class BlueRibbonCrawlerTest {

    private static WireMockServer wireMockServer;
    private BlueRibbonCrawler crawler;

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
        crawler = new BlueRibbonCrawler(webClient, wireMockServer.baseUrl());
    }

    @Test
    @DisplayName("CP 타입이 BLUE_RIBBON이어야 한다")
    void shouldReturnBlueRibbonCpType() {
        assertThat(crawler.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("API 응답이 비어있을 때 빈 결과 반환")
    void shouldReturnEmptyResultsWhenApiReturnsEmpty() {
        // given - 각 리본 타입에 대해 빈 결과 반환
        for (String ribbonType : List.of("RIBBON_THREE", "RIBBON_TWO", "RIBBON_ONE")) {
            stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                    .withQueryParam("ribbonType", equalTo(ribbonType))
                    .withQueryParam("page", equalTo("0"))
                    .willReturn(aResponse()
                            .withHeader("Content-Type", "application/json")
                            .withBody(createEmptyResponse())));
        }

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("API 응답에서 식당 데이터를 파싱해야 한다")
    void shouldParseRestaurantDataFromApiResponse() {
        // given - RIBBON_THREE에만 데이터 있음
        stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                .withQueryParam("ribbonType", equalTo("RIBBON_THREE"))
                .withQueryParam("page", equalTo("0"))
                .withQueryParam("size", equalTo("30"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "_embedded": {
                                    "restaurants": [
                                        {
                                            "id": 12345,
                                            "headerInfo": {
                                                "nameKR": "봉래헌",
                                                "ribbonType": "RIBBON_THREE"
                                            },
                                            "defaultInfo": {
                                                "phone": "02-1234-5678",
                                                "website": "https://example.com",
                                                "websiteInstagram": null
                                            },
                                            "juso": {
                                                "roadAddrPart1": "서울 강남구 테헤란로 123",
                                                "jibunAddr": null,
                                                "siNm": "서울특별시"
                                            },
                                            "gps": {
                                                "latitude": 37.5665,
                                                "longitude": 126.9780
                                            },
                                            "statusInfo": {
                                                "parking": "발레 파킹",
                                                "menu": "한정식 코스"
                                            },
                                            "foodTypes": ["한식", "한정식"]
                                        }
                                    ]
                                },
                                "page": {
                                    "size": 30,
                                    "totalElements": 1,
                                    "totalPages": 1,
                                    "number": 0
                                }
                            }
                            """)));

        // 나머지 리본 타입은 빈 결과
        for (String ribbonType : List.of("RIBBON_TWO", "RIBBON_ONE")) {
            stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                    .withQueryParam("ribbonType", equalTo(ribbonType))
                    .withQueryParam("page", equalTo("0"))
                    .willReturn(aResponse()
                            .withHeader("Content-Type", "application/json")
                            .withBody(createEmptyResponse())));
        }

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).success()).isTrue();
        assertThat(results.get(0).cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(results.get(0).cpId()).isEqualTo(12345L);
    }

    @Test
    @DisplayName("여러 페이지의 데이터를 수집해야 한다")
    void shouldCrawlMultiplePages() {
        // given - RIBBON_THREE, RIBBON_TWO는 빈 결과
        for (String ribbonType : List.of("RIBBON_THREE", "RIBBON_TWO")) {
            stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                    .withQueryParam("ribbonType", equalTo(ribbonType))
                    .withQueryParam("page", equalTo("0"))
                    .willReturn(aResponse()
                            .withHeader("Content-Type", "application/json")
                            .withBody(createEmptyResponse())));
        }

        // RIBBON_ONE 첫 페이지: 30개 (totalElements: 35, totalPages: 2)
        stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                .withQueryParam("ribbonType", equalTo("RIBBON_ONE"))
                .withQueryParam("page", equalTo("0"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createRestaurantsResponse(30, 0, 35))));

        // RIBBON_ONE 두 번째 페이지: 5개
        stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                .withQueryParam("ribbonType", equalTo("RIBBON_ONE"))
                .withQueryParam("page", equalTo("1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(createRestaurantsResponse(5, 1, 35))));

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).hasSize(35);
    }

    @Test
    @DisplayName("API 오류 시 빈 결과를 반환해야 한다")
    void shouldReturnEmptyOnApiError() {
        // given - 모든 리본 타입에서 오류 발생
        for (String ribbonType : List.of("RIBBON_THREE", "RIBBON_TWO", "RIBBON_ONE")) {
            stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                    .withQueryParam("ribbonType", equalTo(ribbonType))
                    .withQueryParam("page", equalTo("0"))
                    .willReturn(aResponse()
                            .withStatus(500)));
        }

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("page 정보가 없을 때 빈 결과를 반환해야 한다")
    void shouldReturnEmptyWhenNoPageInfo() {
        // given - page 정보 없는 응답
        for (String ribbonType : List.of("RIBBON_THREE", "RIBBON_TWO", "RIBBON_ONE")) {
            stubFor(get(urlPathEqualTo("/api/v1/restaurants"))
                    .withQueryParam("ribbonType", equalTo(ribbonType))
                    .withQueryParam("page", equalTo("0"))
                    .willReturn(aResponse()
                            .withHeader("Content-Type", "application/json")
                            .withBody("""
                                {
                                    "_embedded": {
                                        "restaurants": []
                                    }
                                }
                                """)));
        }

        // when
        List<CrawlResult> results = crawler.crawl();

        // then
        assertThat(results).isEmpty();
    }

    private String createEmptyResponse() {
        return """
            {
                "_embedded": {"restaurants": []},
                "page": {"size": 30, "totalElements": 0, "totalPages": 0, "number": 0}
            }
            """;
    }

    private String createRestaurantsResponse(int count, int page, int totalElements) {
        StringBuilder restaurants = new StringBuilder();
        int startId = page * 30;
        for (int i = 0; i < count; i++) {
            if (i > 0) restaurants.append(",");
            restaurants.append(String.format("""
                {
                    "id": %d,
                    "headerInfo": {"nameKR": "식당%d", "ribbonType": "RIBBON_ONE"},
                    "defaultInfo": {"phone": null, "website": null, "websiteInstagram": null},
                    "juso": {"roadAddrPart1": "서울", "jibunAddr": null, "siNm": "서울"},
                    "gps": {"latitude": 37.5, "longitude": 127.0},
                    "statusInfo": {"parking": null, "menu": null},
                    "foodTypes": []
                }
                """, startId + i, startId + i));
        }

        int totalPages = (int) Math.ceil((double) totalElements / 30);
        return String.format("""
            {
                "_embedded": {"restaurants": [%s]},
                "page": {"size": 30, "totalElements": %d, "totalPages": %d, "number": %d}
            }
            """, restaurants, totalElements, totalPages, page);
    }
}
