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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class BlueRibbonCrawler implements Crawler {

    private static final String DEFAULT_BASE_URL = "https://www.bluer.co.kr";
    private static final String SEARCH_TAB_PATH = "/api/v1/search-single-tab";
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

            Map<String, Integer> ribbonCounts = fetchRibbonCounts();
            if (ribbonCounts.isEmpty()) {
                log.warn("No ribbon counts found");
                return results;
            }

            for (String ribbonType : RIBBON_TYPES) {
                int count = ribbonCounts.getOrDefault(ribbonType, 0);
                if (count > 0) {
                    log.info("Fetching {} restaurants of type {}", count, ribbonType);
                    List<CrawlResult> typeResults = fetchRestaurantsByType(ribbonType, count);
                    results.addAll(typeResults);
                }
            }

            log.info("BlueRibbon crawl completed: {} results", results.size());
        } catch (Exception e) {
            log.error("Error during BlueRibbon crawl: {}", e.getMessage(), e);
        }

        return results;
    }

    private Map<String, Integer> fetchRibbonCounts() {
        Map<String, Integer> counts = new HashMap<>();

        try {
            String response = webClient.get()
                    .uri(baseUrl + SEARCH_TAB_PATH + "?searchMode=ribbonType")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                return counts;
            }

            JsonNode root = objectMapper.readTree(response);
            JsonNode ribbonCount = root.get("ribbonCount");

            if (ribbonCount != null) {
                for (String type : RIBBON_TYPES) {
                    JsonNode countNode = ribbonCount.get(type);
                    if (countNode != null) {
                        counts.put(type, countNode.asInt(0));
                    }
                }
            }
        } catch (WebClientResponseException e) {
            log.error("API error fetching ribbon counts: {} {}", e.getStatusCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching ribbon counts: {}", e.getMessage());
        }

        return counts;
    }

    private List<CrawlResult> fetchRestaurantsByType(String ribbonType, int totalCount) {
        List<CrawlResult> results = new ArrayList<>();
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

        for (int page = 0; page < totalPages; page++) {
            try {
                String url = baseUrl + RESTAURANTS_PATH +
                        "?ribbonType=" + ribbonType +
                        "&page=" + page +
                        "&size=" + PAGE_SIZE +
                        "&searchMode=ribbonType";

                String response = webClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                if (response == null) {
                    continue;
                }

                List<CrawlResult> pageResults = parseRestaurantsResponse(response);
                results.addAll(pageResults);

                log.debug("Fetched page {}/{} for {}: {} restaurants",
                        page + 1, totalPages, ribbonType, pageResults.size());
            } catch (WebClientResponseException e) {
                log.error("API error fetching restaurants page {}: {} {}",
                        page, e.getStatusCode(), e.getMessage());
            } catch (Exception e) {
                log.error("Error fetching restaurants page {}: {}", page, e.getMessage());
            }
        }

        return results;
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

    private Map<String, Object> parseRestaurant(JsonNode restaurant) {
        Map<String, Object> rawData = new HashMap<>();

        rawData.put("_id", restaurant.get("id").asLong());

        // headerInfo
        JsonNode headerInfo = restaurant.get("headerInfo");
        if (headerInfo != null) {
            Map<String, Object> header = new HashMap<>();
            header.put("nameKR", getTextOrNull(headerInfo, "nameKR"));
            header.put("ribbonType", getTextOrNull(headerInfo, "ribbonType"));
            rawData.put("headerInfo", header);
        }

        // defaultInfo
        JsonNode defaultInfo = restaurant.get("defaultInfo");
        if (defaultInfo != null) {
            Map<String, Object> info = new HashMap<>();
            info.put("phone", getTextOrNull(defaultInfo, "phone"));
            info.put("website", getTextOrNull(defaultInfo, "website"));
            info.put("websiteInstagram", getTextOrNull(defaultInfo, "websiteInstagram"));
            rawData.put("defaultInfo", info);
        }

        // juso
        JsonNode juso = restaurant.get("juso");
        if (juso != null) {
            Map<String, Object> address = new HashMap<>();
            address.put("roadAddrPart1", getTextOrNull(juso, "roadAddrPart1"));
            address.put("jibunAddr", getTextOrNull(juso, "jibunAddr"));
            address.put("siNm", getTextOrNull(juso, "siNm"));
            rawData.put("juso", address);
        }

        // gps
        JsonNode gps = restaurant.get("gps");
        if (gps != null) {
            Map<String, Object> coords = new HashMap<>();
            coords.put("latitude", gps.get("latitude") != null && !gps.get("latitude").isNull()
                    ? gps.get("latitude").asDouble() : null);
            coords.put("longitude", gps.get("longitude") != null && !gps.get("longitude").isNull()
                    ? gps.get("longitude").asDouble() : null);
            rawData.put("gps", coords);
        }

        // statusInfo
        JsonNode statusInfo = restaurant.get("statusInfo");
        if (statusInfo != null) {
            Map<String, Object> status = new HashMap<>();
            status.put("parking", getTextOrNull(statusInfo, "parking"));
            status.put("menu", getTextOrNull(statusInfo, "menu"));
            rawData.put("statusInfo", status);
        }

        // foodTypes
        JsonNode foodTypes = restaurant.get("foodTypes");
        if (foodTypes != null && foodTypes.isArray()) {
            List<String> types = new ArrayList<>();
            for (JsonNode type : foodTypes) {
                if (!type.isNull()) {
                    types.add(type.asText());
                }
            }
            rawData.put("foodTypes", types);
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
}
