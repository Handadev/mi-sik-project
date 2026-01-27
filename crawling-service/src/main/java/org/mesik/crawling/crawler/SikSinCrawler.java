package org.mesik.crawling.crawler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.*;

@Slf4j
@Component
public class SikSinCrawler implements Crawler {

    private static final String DEFAULT_API_BASE_URL = "https://api.siksinhot.com";
    private static final String DEFAULT_WEB_BASE_URL = "https://www.siksinhot.com";
    private static final String AREA_PATH = "/v1/hp/area";
    private static final String HP_PATH = "/v1/hp";
    private static final int PAGE_SIZE = 30;
    private static final Set<String> FOREIGN_AREAS = Set.of(
            "일본", "해외", "중국", "태국", "베트남", "미국", "유럽"
    );

    private final WebClient webClient;
    private final BrowserManager browserManager;
    private final String apiBaseUrl;
    private final String webBaseUrl;
    private final ObjectMapper objectMapper;

    public SikSinCrawler(
            WebClient webClient,
            BrowserManager browserManager,
            @Value("${crawling.siksin.api-base-url:" + DEFAULT_API_BASE_URL + "}") String apiBaseUrl,
            @Value("${crawling.siksin.web-base-url:" + DEFAULT_WEB_BASE_URL + "}") String webBaseUrl) {
        this.webClient = webClient;
        this.browserManager = browserManager;
        this.apiBaseUrl = apiBaseUrl;
        this.webBaseUrl = webBaseUrl;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public CpType getCpType() {
        return CpType.SIK_SIN;
    }

    @Override
    public List<CrawlResult> crawl() {
        List<CrawlResult> results = new ArrayList<>();
        Page page = null;

        try {
            log.info("Starting SikSin crawl via API");

            // 1. Playwright로 토큰 추출
            page = browserManager.createPage();
            String token = extractToken(page);

            if (token == null || token.isBlank()) {
                log.error("Failed to extract SikSin auth token");
                return results;
            }

            log.info("Successfully extracted SikSin auth token");

            // 2. 지역 목록 조회
            List<Area> areas = fetchAreas(token);
            if (areas.isEmpty()) {
                log.warn("No areas found");
                return results;
            }

            log.info("Found {} Korean areas to crawl", areas.size());

            // 3. 지역별 식당 목록 조회
            for (Area area : areas) {
                List<CrawlResult> areaResults = fetchRestaurantsByArea(token, area);
                results.addAll(areaResults);
                log.info("Fetched {} restaurants from {}", areaResults.size(), area.name());
            }

            log.info("SikSin crawl completed: {} results", results.size());
        } catch (Exception e) {
            log.error("Error during SikSin crawl: {}", e.getMessage(), e);
        } finally {
            browserManager.closePage(page);
        }

        return results;
    }

    private String extractToken(Page page) {
        try {
            page.navigate(webBaseUrl);
            page.waitForLoadState();

            Object result = page.evaluate("() => window.__INITIAL_STATE__?.token || window.__INITIAL_STATE__?.auth?.token");
            if (result != null) {
                return result.toString();
            }
        } catch (Exception e) {
            log.error("Error extracting token: {}", e.getMessage());
        }
        return null;
    }

    private List<Area> fetchAreas(String token) {
        List<Area> areas = new ArrayList<>();

        try {
            String response = webClient.get()
                    .uri(apiBaseUrl + AREA_PATH)
                    .header("Siksinoauth", token)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                return areas;
            }

            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.get("data");

            if (data != null && data.isArray()) {
                for (JsonNode areaNode : data) {
                    String name = areaNode.get("upHpAreaNm").asText();

                    // 국외 지역 필터링
                    if (isForeignArea(name)) {
                        log.debug("Skipping foreign area: {}", name);
                        continue;
                    }

                    int id = areaNode.get("upHpAreaId").asInt();
                    areas.add(new Area(id, name));
                }
            }
        } catch (WebClientResponseException e) {
            log.error("API error fetching areas: {} {}", e.getStatusCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching areas: {}", e.getMessage());
        }

        return areas;
    }

    private boolean isForeignArea(String areaName) {
        if (areaName == null) return true;
        return FOREIGN_AREAS.stream().anyMatch(areaName::contains);
    }

    private List<CrawlResult> fetchRestaurantsByArea(String token, Area area) {
        List<CrawlResult> results = new ArrayList<>();
        int offset = 0;
        int totalCount = Integer.MAX_VALUE;

        while (offset < totalCount) {
            try {
                final int currentOffset = offset;
                String response = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path(HP_PATH)
                                .queryParam("upHpAreaId", area.id())
                                .queryParam("idx", currentOffset)
                                .queryParam("limit", PAGE_SIZE)
                                .queryParam("adYn", "Y")
                                .queryParam("isBestOrd", "Y")
                                .build())
                        .header("Siksinoauth", token)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                if (response == null) {
                    break;
                }

                JsonNode root = objectMapper.readTree(response);
                JsonNode data = root.get("data");

                if (data == null) {
                    break;
                }

                totalCount = data.get("totCnt").asInt(0);
                JsonNode hpList = data.get("hpList");

                if (hpList == null || !hpList.isArray() || hpList.isEmpty()) {
                    break;
                }

                for (JsonNode hp : hpList) {
                    try {
                        Long id = hp.get("hpIdx").asLong();
                        Map<String, Object> rawData = parseRestaurant(hp, area.name());
                        results.add(CrawlResult.success(CpType.SIK_SIN, id, rawData));
                    } catch (Exception e) {
                        log.error("Error parsing restaurant: {}", e.getMessage());
                    }
                }

                offset += PAGE_SIZE;
                log.debug("Fetched {}/{} restaurants from {}", Math.min(offset, totalCount), totalCount, area.name());

            } catch (WebClientResponseException e) {
                log.error("API error fetching restaurants: {} {}", e.getStatusCode(), e.getMessage());
                break;
            } catch (Exception e) {
                log.error("Error fetching restaurants: {}", e.getMessage());
                break;
            }
        }

        return results;
    }

    private Map<String, Object> parseRestaurant(JsonNode hp, String province) {
        Map<String, Object> rawData = new HashMap<>();

        rawData.put("_id", hp.get("hpIdx").asLong());
        rawData.put("pname", getTextOrNull(hp, "pname"));
        rawData.put("addr", getTextOrNull(hp, "addr"));
        rawData.put("addr2", getTextOrNull(hp, "addr2"));
        rawData.put("lat", getDoubleOrNull(hp, "lat"));
        rawData.put("lng", getDoubleOrNull(hp, "lng"));
        rawData.put("bestOrd", getIntOrNull(hp, "bestOrd"));
        rawData.put("score", getDoubleOrNull(hp, "score"));
        rawData.put("hpSchCateNm", getTextOrNull(hp, "hpSchCateNm"));
        rawData.put("parkingYn", getTextOrNull(hp, "parkingYn"));
        rawData.put("valletYn", getTextOrNull(hp, "valletYn"));
        rawData.put("province", province);

        // menu
        JsonNode menuNode = hp.get("menu");
        if (menuNode != null && menuNode.isArray()) {
            List<Map<String, Object>> menus = new ArrayList<>();
            for (JsonNode menuItem : menuNode) {
                Map<String, Object> menu = new HashMap<>();
                menu.put("menuNm", getTextOrNull(menuItem, "menuNm"));
                menu.put("price", getLongOrNull(menuItem, "price"));
                menus.add(menu);
            }
            rawData.put("menu", menus);
        }

        return rawData;
    }

    private String getTextOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asText();
    }

    private Double getDoubleOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asDouble();
    }

    private Integer getIntOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asInt();
    }

    private Long getLongOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asLong();
    }

    private record Area(int id, String name) {}
}
