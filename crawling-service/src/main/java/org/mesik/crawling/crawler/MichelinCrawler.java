package org.mesik.crawling.crawler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class MichelinCrawler implements Crawler {

    private static final String DEFAULT_BASE_URL = "https://guide.michelin.com";
    private static final String KOREA_RESTAURANTS_PATH = "/kr/ko/restaurants";
    private static final Pattern ALGOLIA_URL_PATTERN = Pattern.compile("algolia.*net.*queries", Pattern.CASE_INSENSITIVE);
    private static final Pattern OBJECT_ID_PATTERN = Pattern.compile("^[a-z]{2}-(\\d+)$");
    private static final int MAX_PAGES = 50;
    private static final int PAGE_DELAY_MS = 2000;

    private final BrowserManager browserManager;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public MichelinCrawler(
            BrowserManager browserManager,
            @Value("${crawling.michelin.base-url:" + DEFAULT_BASE_URL + "}") String baseUrl) {
        this.browserManager = browserManager;
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public CpType getCpType() {
        return CpType.MICHELIN;
    }

    @Override
    public List<CrawlResult> crawl() {
        List<CrawlResult> results = new CopyOnWriteArrayList<>();
        Set<Long> seenIds = Collections.synchronizedSet(new HashSet<>());
        Page page = null;

        try {
            log.info("Starting Michelin crawl via response interception");

            page = browserManager.createPage();
            AtomicInteger totalPages = new AtomicInteger(1);
            AtomicInteger currentPage = new AtomicInteger(0);

            // Response interception 설정
            final Page finalPage = page;
            page.onResponse(response -> {
                String url = response.url();
                if (isAlgoliaApiUrl(url)) {
                    try {
                        String body = response.text();
                        List<CrawlResult> pageResults = parseAlgoliaResponse(body, seenIds);
                        results.addAll(pageResults);

                        // 총 페이지 수 업데이트
                        JsonNode root = objectMapper.readTree(body);
                        JsonNode firstResult = root.get("results").get(0);
                        int nbPages = firstResult.get("nbPages").asInt(1);
                        totalPages.set(nbPages);

                        log.debug("Captured {} restaurants from Algolia response (page {}/{})",
                                pageResults.size(), currentPage.get() + 1, totalPages.get());
                    } catch (Exception e) {
                        log.error("Error processing Algolia response: {}", e.getMessage());
                    }
                }
            });

            // 첫 페이지 로드
            String firstPageUrl = baseUrl + KOREA_RESTAURANTS_PATH;
            page.navigate(firstPageUrl);
            page.waitForLoadState();
            Thread.sleep(PAGE_DELAY_MS);
            currentPage.incrementAndGet();

            // 나머지 페이지 순회
            while (currentPage.get() < totalPages.get() && currentPage.get() < MAX_PAGES) {
                int nextPage = currentPage.get() + 1;
                String pageUrl = baseUrl + KOREA_RESTAURANTS_PATH + "/page/" + nextPage;

                log.debug("Navigating to page {}/{}", nextPage, totalPages.get());
                page.navigate(pageUrl);
                page.waitForLoadState();
                Thread.sleep(PAGE_DELAY_MS);
                currentPage.incrementAndGet();
            }

            log.info("Michelin crawl completed: {} unique results", results.size());
        } catch (Exception e) {
            log.error("Error during Michelin crawl: {}", e.getMessage(), e);
        } finally {
            browserManager.closePage(page);
        }

        return new ArrayList<>(results);
    }

    private boolean isAlgoliaApiUrl(String url) {
        return url != null && ALGOLIA_URL_PATTERN.matcher(url).find();
    }

    private List<CrawlResult> parseAlgoliaResponse(String responseBody, Set<Long> seenIds) {
        List<CrawlResult> results = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode resultsNode = root.get("results");

            if (resultsNode == null || !resultsNode.isArray() || resultsNode.isEmpty()) {
                return results;
            }

            JsonNode firstResult = resultsNode.get(0);
            JsonNode hits = firstResult.get("hits");

            if (hits == null || !hits.isArray()) {
                return results;
            }

            for (JsonNode hit : hits) {
                try {
                    // 한국 데이터만 필터링
                    JsonNode country = hit.get("country");
                    if (country == null || !"KR".equals(country.get("code").asText())) {
                        continue;
                    }

                    Long id = extractIdFromObjectId(hit.get("objectID").asText());
                    if (id == null) {
                        // objectID에서 ID 추출 실패 시 해시 기반 ID 생성
                        id = (long) Math.abs(hit.get("objectID").asText().hashCode());
                    }

                    // 중복 체크
                    if (!seenIds.add(id)) {
                        continue;
                    }

                    Map<String, Object> rawData = parseRestaurant(hit, id);
                    results.add(CrawlResult.success(CpType.MICHELIN, id, rawData));
                } catch (Exception e) {
                    log.error("Error parsing restaurant hit: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error parsing Algolia response: {}", e.getMessage());
        }

        return results;
    }

    private Long extractIdFromObjectId(String objectId) {
        if (objectId == null) return null;

        Matcher matcher = OBJECT_ID_PATTERN.matcher(objectId);
        if (matcher.find()) {
            try {
                return Long.parseLong(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Map<String, Object> parseRestaurant(JsonNode hit, Long id) {
        Map<String, Object> rawData = new HashMap<>();

        rawData.put("_id", id);
        rawData.put("name", getTextOrNull(hit, "name"));

        // _geoloc
        JsonNode geoloc = hit.get("_geoloc");
        if (geoloc != null) {
            Map<String, Object> coords = new HashMap<>();
            coords.put("lat", getDoubleOrNull(geoloc, "lat"));
            coords.put("lng", getDoubleOrNull(geoloc, "lng"));
            rawData.put("_geoloc", coords);
        }

        // city
        JsonNode city = hit.get("city");
        if (city != null) {
            Map<String, Object> cityMap = new HashMap<>();
            cityMap.put("name", getTextOrNull(city, "name"));
            rawData.put("city", cityMap);
        }

        // cuisines
        JsonNode cuisines = hit.get("cuisines");
        if (cuisines != null && cuisines.isArray()) {
            List<Map<String, String>> cuisineList = new ArrayList<>();
            for (JsonNode cuisine : cuisines) {
                Map<String, String> c = new HashMap<>();
                c.put("label", getTextOrNull(cuisine, "label"));
                cuisineList.add(c);
            }
            rawData.put("cuisines", cuisineList);
        }

        // awards
        rawData.put("michelin_award", getTextOrNull(hit, "michelin_award"));
        rawData.put("green_star", getTextOrNull(hit, "green_star"));
        rawData.put("url", getTextOrNull(hit, "url"));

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
}
