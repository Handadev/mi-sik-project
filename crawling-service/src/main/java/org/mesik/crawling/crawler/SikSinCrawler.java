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

    // 제외할 지역 ID (해외)
    private static final Set<Integer> EXCEPTED_AREA_IDS = Set.of(
            406, 1072, 407, 408, 403, 680, 1042, 409, 404, 405, 683, 681, 410, 682
    );

    // 유효한 지역명
    private static final Set<String> VALID_PROVINCES = Set.of(
            "경기도", "충청북도", "서울특별시", "경상남도", "경상북도",
            "전라남도", "전북특별자치도", "인천광역시", "강원특별자치도",
            "부산광역시", "제주특별자치도", "대구광역시", "대전광역시",
            "광주광역시", "울산광역시", "세종특별자치시", "충청남도"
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
                log.info("Fetched {} restaurants from area {}", areaResults.size(), area.id());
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

            // __INITIAL_STATE__ 전체 객체를 가져와서 파싱
            Object result = page.evaluate("() => JSON.stringify(window.__INITIAL_STATE__)");
            if (result != null) {
                String jsonStr = result.toString();
                JsonNode initialState = objectMapper.readTree(jsonStr);
                JsonNode tokenNode = initialState.get("token");
                if (tokenNode != null && !tokenNode.isNull()) {
                    return tokenNode.asText();
                }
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
            JsonNode list = data.get("list");

            if (list != null && list.isArray()) {
                for (JsonNode areaNode : list) {
                    int id = areaNode.get("upHpAreaId").asInt();

                    // 제외 지역 ID 필터링 (해외)
                    if (EXCEPTED_AREA_IDS.contains(id)) {
                        log.debug("Skipping excepted area id: {}", id);
                        continue;
                    }

                    int bestCnt = areaNode.get("bestCnt").asInt(0);
                    areas.add(new Area(id, bestCnt));
                }
            }
        } catch (WebClientResponseException e) {
            log.error("API error fetching areas: {} {}", e.getStatusCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching areas: {}", e.getMessage());
        }

        return areas;
    }

    private List<CrawlResult> fetchRestaurantsByArea(String token, Area area) {
        List<CrawlResult> results = new ArrayList<>();
        int offset = 0;
        int totalCount = area.bestCnt(); // bestCnt 기준으로 페이지네이션

        if (totalCount == 0) {
            log.debug("Area {} has no best restaurants", area.id());
            return results;
        }

        while (offset < totalCount) {
            try {
                String url = String.format("%s%s?upHpAreaId=%d&idx=%d&limit=%d&adYn=Y&isBestOrd=Y",
                        apiBaseUrl, HP_PATH, area.id(), offset, PAGE_SIZE);

                String response = webClient.get()
                        .uri(url)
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

                // data.list 사용 (hpList가 아님)
                JsonNode list = data.get("list");

                if (list == null || !list.isArray() || list.isEmpty()) {
                    break;
                }

                for (JsonNode hp : list) {
                    try {
                        // pid 필드 사용 (hpIdx가 아님)
                        Long id = hp.get("pid").asLong();
                        Map<String, Object> rawData = parseRestaurant(hp);

                        // province 추출 및 검증
                        addProvinceData(rawData);

                        if (!validateProvince(rawData)) {
                            log.debug("Skipping restaurant with invalid province: {}", rawData.get("pname"));
                            continue;
                        }

                        results.add(CrawlResult.success(CpType.SIK_SIN, id, rawData));
                    } catch (Exception e) {
                        log.error("Error parsing restaurant: {}", e.getMessage());
                    }
                }

                offset += PAGE_SIZE;
                log.debug("Fetched {}/{} restaurants from area {}", Math.min(offset, totalCount), totalCount, area.id());

                // 서버 부하 방지를 위한 딜레이
                if (offset < totalCount) {
                    Thread.sleep(3000);
                }

            } catch (WebClientResponseException e) {
                log.error("API error fetching restaurants: {} {}", e.getStatusCode(), e.getMessage());
                break;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Crawling interrupted");
                break;
            } catch (Exception e) {
                log.error("Error fetching restaurants: {}", e.getMessage());
                break;
            }
        }

        return results;
    }

    private Map<String, Object> parseRestaurant(JsonNode hp) {
        Map<String, Object> rawData = new HashMap<>();

        // pid 필드 사용 (hpIdx가 아님)
        rawData.put("_id", hp.get("pid").asLong());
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

    /**
     * 주소에서 province를 추출하여 rawData에 추가
     */
    private void addProvinceData(Map<String, Object> rawData) {
        // addr2 우선, 없으면 addr 사용
        String address = (String) rawData.get("addr2");
        if (address == null || address.isBlank()) {
            address = (String) rawData.get("addr");
        }

        if (address == null || address.isBlank()) {
            rawData.put("province", null);
            return;
        }

        // 주소에서 첫 번째 단어 추출
        String[] parts = address.trim().split("\\s+");
        if (parts.length > 0) {
            String rawProvince = parts[0];
            String convertedProvince = convertProvince(rawProvince);
            rawData.put("province", convertedProvince);
        } else {
            rawData.put("province", null);
        }
    }

    /**
     * 지역명을 표준 형식으로 변환
     */
    private String convertProvince(String province) {
        if (province == null) {
            return null;
        }

        return switch (province) {
            case "서울" -> "서울특별시";
            case "경기" -> "경기도";
            case "인천" -> "인천광역시";
            case "부산" -> "부산광역시";
            case "대구" -> "대구광역시";
            case "대전" -> "대전광역시";
            case "광주" -> "광주광역시";
            case "울산" -> "울산광역시";
            case "세종" -> "세종특별자치시";
            case "강원" -> "강원특별자치도";
            case "충북" -> "충청북도";
            case "충남" -> "충청남도";
            case "전북" -> "전북특별자치도";
            case "전남" -> "전라남도";
            case "경북" -> "경상북도";
            case "경남" -> "경상남도";
            case "제주" -> "제주특별자치도";
            default -> province; // 이미 정식 명칭인 경우
        };
    }

    /**
     * province가 유효한 국내 지역인지 검증
     */
    private boolean validateProvince(Map<String, Object> rawData) {
        String province = (String) rawData.get("province");
        if (province == null || province.isBlank()) {
            return false;
        }
        return VALID_PROVINCES.contains(province);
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

    private record Area(int id, int bestCnt) {}
}
