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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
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
            AtomicReference<CountDownLatch> responseLatch = new AtomicReference<>(new CountDownLatch(1));
            AtomicBoolean reachedNonKorea = new AtomicBoolean(false);

            // Response interception 설정
            page.onResponse(response -> {
                String url = response.url();
                if (isAlgoliaApiUrl(url)) {
                    try {
                        String body = response.text();
                        ParseResult parseResult = parseAlgoliaResponse(body, seenIds);
                        results.addAll(parseResult.results());

                        // 마지막 데이터가 KR이 아니면 크롤링 중지 플래그 설정
                        if (parseResult.lastItemNonKorea()) {
                            reachedNonKorea.set(true);
                            log.info("Reached non-Korea data, will stop after this page");
                        }

                        // 총 페이지 수 업데이트
                        JsonNode root = objectMapper.readTree(body);
                        JsonNode firstResult = root.get("results").get(0);
                        int nbPages = firstResult.get("nbPages").asInt(1);
                        totalPages.set(nbPages);

                        log.debug("Captured {} restaurants from Algolia response (page {}/{})",
                                parseResult.results().size(), currentPage.get() + 1, totalPages.get());
                    } catch (Exception e) {
                        log.error("Error processing Algolia response: {}", e.getMessage());
                    } finally {
                        // 응답 처리 완료 신호
                        responseLatch.get().countDown();
                    }
                }
            });

            // 첫 페이지 로드
            String firstPageUrl = baseUrl + KOREA_RESTAURANTS_PATH;
            page.navigate(firstPageUrl);
            page.waitForLoadState();
            waitForResponse(responseLatch, currentPage.get() + 1);
            currentPage.incrementAndGet();

            // 나머지 페이지 순회 (한국 데이터가 끝나면 중지)
            while (currentPage.get() < totalPages.get() && currentPage.get() < MAX_PAGES && !reachedNonKorea.get()) {
                int nextPage = currentPage.get() + 1;
                String pageUrl = baseUrl + KOREA_RESTAURANTS_PATH + "/page/" + nextPage;

                // 다음 응답을 위한 새 latch 설정
                responseLatch.set(new CountDownLatch(1));

                log.debug("Navigating to page {}/{}", nextPage, totalPages.get());
                page.navigate(pageUrl);
                page.waitForLoadState();
                waitForResponse(responseLatch, nextPage);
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

    private void waitForResponse(AtomicReference<CountDownLatch> latchRef, int pageNum) {
        try {
            boolean completed = latchRef.get().await(10, TimeUnit.SECONDS);
            if (!completed) {
                log.warn("Timeout waiting for Algolia response on page {}", pageNum);
            }
            // 추가 안정화 대기
            Thread.sleep(PAGE_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for response on page {}", pageNum);
        }
    }

    private boolean isAlgoliaApiUrl(String url) {
        return url != null && ALGOLIA_URL_PATTERN.matcher(url).find();
    }

    private record ParseResult(List<CrawlResult> results, boolean lastItemNonKorea) {}

    private ParseResult parseAlgoliaResponse(String responseBody, Set<Long> seenIds) {
        List<CrawlResult> results = new ArrayList<>();
        boolean lastItemNonKorea = false;

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode resultsNode = root.get("results");

            if (resultsNode == null || !resultsNode.isArray() || resultsNode.isEmpty()) {
                return new ParseResult(results, false);
            }

            JsonNode firstResult = resultsNode.get(0);
            JsonNode hits = firstResult.get("hits");

            if (hits == null || !hits.isArray() || hits.isEmpty()) {
                return new ParseResult(results, false);
            }

            // 마지막 데이터의 country 확인 (Python 원본 로직)
            JsonNode lastHit = hits.get(hits.size() - 1);
            JsonNode lastCountry = lastHit.get("country");
            if (lastCountry == null || !"KR".equals(lastCountry.get("code").asText())) {
                lastItemNonKorea = true;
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

        return new ParseResult(results, lastItemNonKorea);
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

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseRestaurant(JsonNode hit, Long id) {
        // 원본 데이터 그대로 변환
        Map<String, Object> rawData = objectMapper.convertValue(hit, Map.class);

        // objectID → _id 변환
        rawData.put("_id", id);

        return rawData;
    }
}
