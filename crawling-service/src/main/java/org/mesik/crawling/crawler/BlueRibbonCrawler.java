package org.mesik.crawling.crawler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.CpType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class BlueRibbonCrawler implements Crawler {

    private static final String DEFAULT_BASE_URL = "https://www.bluer.co.kr";
    private static final String RESTAURANTS_PATH = "/api/v1/restaurants";
    private static final int PAGE_SIZE = 30;
    private static final List<String> RIBBON_TYPES = List.of("RIBBON_THREE", "RIBBON_TWO", "RIBBON_ONE");

    private final WebClient webClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public BlueRibbonCrawler(
            WebClient webClient,
            @Value("${crawling.blueribbon.base-url:" + DEFAULT_BASE_URL + "}") String baseUrl) {
        this.webClient = webClient;
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public CpType getCpType() {
        return CpType.BLUE_RIBBON;
    }

    @Override
    public List<CrawlResult> crawl() {
        List<CrawlResult> results = new ArrayList<>();

        try {
            log.info("Starting BlueRibbon crawl via API");

            for (String ribbonType : RIBBON_TYPES) {
                log.info("Fetching restaurants of type {}", ribbonType);
                List<CrawlResult> typeResults = fetchRestaurantsByType(ribbonType);
                results.addAll(typeResults);
                log.info("Fetched {} restaurants for type {}", typeResults.size(), ribbonType);
            }

            log.info("BlueRibbon crawl completed: {} results", results.size());
        } catch (Exception e) {
            log.error("Error during BlueRibbon crawl: {}", e.getMessage(), e);
        }

        return results;
    }

    private List<CrawlResult> fetchRestaurantsByType(String ribbonType) {
        List<CrawlResult> results = new ArrayList<>();

        try {
            // 첫 페이지(page=0) 호출하여 totalPages 정보 획득
            String firstPageResponse = fetchPage(ribbonType, 0);
            if (firstPageResponse == null) {
                return results;
            }

            JsonNode root = objectMapper.readTree(firstPageResponse);
            JsonNode pageInfo = root.get("page");

            if (pageInfo == null) {
                log.warn("No page info found for ribbonType: {}", ribbonType);
                return results;
            }

            int totalPages = pageInfo.get("totalPages").asInt(0);
            int totalElements = pageInfo.get("totalElements").asInt(0);

            if (totalElements == 0) {
                log.debug("No restaurants found for ribbonType: {}", ribbonType);
                return results;
            }

            log.info("Found {} restaurants ({} pages) for type {}", totalElements, totalPages, ribbonType);

            // 첫 페이지 결과 파싱
            List<CrawlResult> firstPageResults = parseRestaurantsResponse(firstPageResponse);
            results.addAll(firstPageResults);
            log.debug("Fetched page 1/{} for {}: {} restaurants", totalPages, ribbonType, firstPageResults.size());

            // 나머지 페이지 조회
            for (int page = 1; page < totalPages; page++) {
                try {
                    String response = fetchPage(ribbonType, page);
                    if (response == null) {
                        continue;
                    }

                    List<CrawlResult> pageResults = parseRestaurantsResponse(response);
                    results.addAll(pageResults);

                    log.debug("Fetched page {}/{} for {}: {} restaurants",
                            page + 1, totalPages, ribbonType, pageResults.size());

                    // 서버 부하 방지를 위한 딜레이
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Crawling interrupted");
                    break;
                } catch (Exception e) {
                    log.error("Error fetching restaurants page {}: {}", page, e.getMessage());
                }
            }
        } catch (WebClientResponseException e) {
            log.error("API error fetching restaurants: {} {}", e.getStatusCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching restaurants: {}", e.getMessage());
        }

        return results;
    }

    private String fetchPage(String ribbonType, int page) {
        String url = baseUrl + RESTAURANTS_PATH +
                "?ribbonType=" + ribbonType +
                "&page=" + page +
                "&size=" + PAGE_SIZE +
                "&searchMode=ribbonType";

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private List<CrawlResult> parseRestaurantsResponse(String response) {
        List<CrawlResult> results = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode embedded = root.get("_embedded");

            if (embedded == null) {
                return results;
            }

            JsonNode restaurants = embedded.get("restaurants");
            if (restaurants == null || !restaurants.isArray()) {
                return results;
            }

            for (JsonNode restaurant : restaurants) {
                try {
                    Long id = restaurant.get("id").asLong();
                    Map<String, Object> rawData = parseRestaurant(restaurant);
                    results.add(CrawlResult.success(CpType.BLUE_RIBBON, id, rawData));
                } catch (Exception e) {
                    log.error("Error parsing restaurant: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error parsing restaurants response: {}", e.getMessage());
        }

        return results;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseRestaurant(JsonNode restaurant) {
        // 원본 데이터 그대로 변환
        Map<String, Object> rawData = objectMapper.convertValue(restaurant, Map.class);

        // id → _id 변환
        rawData.put("_id", restaurant.get("id").asLong());

        return rawData;
    }
}
