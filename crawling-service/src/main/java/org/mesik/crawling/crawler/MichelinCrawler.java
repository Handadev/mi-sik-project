package org.mesik.crawling.crawler;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.crawler.selector.MichelinSelectors;
import org.mesik.crawling.domain.CpType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class MichelinCrawler extends BaseCrawler {

    private static final Pattern ID_PATTERN = Pattern.compile("-(\\d+)$");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+)");

    public MichelinCrawler(
            BrowserManager browserManager,
            @Value("${crawling.page-delay-ms:2000}") int pageDelayMs) {
        super(browserManager, pageDelayMs);
    }

    @Override
    public CpType getCpType() {
        return CpType.MICHELIN;
    }

    @Override
    public String getBaseUrl() {
        return MichelinSelectors.BASE_URL;
    }

    @Override
    protected List<String> crawlListPages(Page page) {
        List<String> detailUrls = new ArrayList<>();

        try {
            // 서울 지역 크롤링
            crawlRegion(page, MichelinSelectors.SEOUL_URL, detailUrls);
            // 부산 지역 크롤링
            crawlRegion(page, MichelinSelectors.BUSAN_URL, detailUrls);
        } catch (Exception e) {
            log.error("Error crawling list pages: {}", e.getMessage());
        }

        return detailUrls;
    }

    private void crawlRegion(Page page, String regionUrl, List<String> detailUrls) throws InterruptedException {
        navigateTo(page, regionUrl);

        boolean hasMore = true;
        while (hasMore) {
            List<Locator> items = page.locator(MichelinSelectors.RESTAURANT_LINK).all();
            for (Locator item : items) {
                String href = item.getAttribute("href");
                if (href != null && href.contains("/restaurant/")) {
                    String fullUrl = href.startsWith("http") ? href : MichelinSelectors.BASE_URL + href;
                    if (!detailUrls.contains(fullUrl)) {
                        detailUrls.add(fullUrl);
                    }
                }
            }

            // Load more or next page
            Locator loadMoreButton = page.locator(MichelinSelectors.LOAD_MORE);
            if (loadMoreButton.count() > 0 && loadMoreButton.isVisible()) {
                loadMoreButton.click();
                page.waitForLoadState();
                Thread.sleep(pageDelayMs);
            } else {
                Locator nextButton = page.locator(MichelinSelectors.NEXT_PAGE);
                if (nextButton.count() > 0 && nextButton.isEnabled()) {
                    nextButton.click();
                    page.waitForLoadState();
                    Thread.sleep(pageDelayMs);
                } else {
                    hasMore = false;
                }
            }
        }
    }

    @Override
    protected CrawlResult crawlDetailPage(Page page, String url) {
        Long id = extractId(url);
        if (id == null) {
            return CrawlResult.failure(getCpType(), null, "Invalid URL: " + url);
        }

        try {
            navigateTo(page, url);

            Map<String, Object> rawData = new HashMap<>();
            rawData.put("_id", id);

            // Basic Info
            rawData.put("name", getTextSafe(page, MichelinSelectors.RESTAURANT_NAME));

            // Address and City
            rawData.put("address", getTextSafe(page, MichelinSelectors.ADDRESS));

            Map<String, Object> city = new HashMap<>();
            city.put("name", getTextSafe(page, MichelinSelectors.CITY));
            rawData.put("city", city);

            // Geolocation from JSON-LD or data attributes
            Map<String, Object> geoloc = extractGeolocation(page);
            rawData.put("_geoloc", geoloc);

            // Michelin Award
            String award = extractMichelinAward(page);
            rawData.put("michelin_award", award);

            // Green Star
            String greenStar = getTextSafe(page, MichelinSelectors.GREEN_STAR);
            rawData.put("green_star", greenStar);

            // Cuisines
            List<Map<String, String>> cuisines = new ArrayList<>();
            List<String> cuisineTexts = getAllTextSafe(page, MichelinSelectors.CUISINES);
            for (String cuisine : cuisineTexts) {
                Map<String, String> cuisineMap = new HashMap<>();
                cuisineMap.put("label", cuisine);
                cuisines.add(cuisineMap);
            }
            rawData.put("cuisines", cuisines);

            // URL
            String canonicalUrl = getAttributeSafe(page, MichelinSelectors.URL, "href");
            rawData.put("url", canonicalUrl != null ? canonicalUrl : url);

            return CrawlResult.success(getCpType(), id, rawData);
        } catch (Exception e) {
            log.error("Error crawling detail page {}: {}", url, e.getMessage());
            return CrawlResult.failure(getCpType(), id, e.getMessage());
        }
    }

    private Map<String, Object> extractGeolocation(Page page) {
        Map<String, Object> geoloc = new HashMap<>();

        // Try JSON-LD first
        String jsonLd = getTextSafe(page, MichelinSelectors.JSON_LD);
        if (jsonLd != null && jsonLd.contains("latitude")) {
            try {
                // Simple extraction without full JSON parsing
                Pattern latPattern = Pattern.compile("\"latitude\"\\s*:\\s*([\\d.-]+)");
                Pattern lngPattern = Pattern.compile("\"longitude\"\\s*:\\s*([\\d.-]+)");

                Matcher latMatcher = latPattern.matcher(jsonLd);
                Matcher lngMatcher = lngPattern.matcher(jsonLd);

                if (latMatcher.find()) {
                    geoloc.put("lat", parseDoubleSafe(latMatcher.group(1)));
                }
                if (lngMatcher.find()) {
                    geoloc.put("lng", parseDoubleSafe(lngMatcher.group(1)));
                }
            } catch (Exception e) {
                log.trace("Error parsing JSON-LD: {}", e.getMessage());
            }
        }

        // Fallback to data attributes
        if (geoloc.isEmpty()) {
            geoloc.put("lat", parseDoubleSafe(getAttributeSafe(page, "[" + MichelinSelectors.GEOLOC_LAT + "]", MichelinSelectors.GEOLOC_LAT)));
            geoloc.put("lng", parseDoubleSafe(getAttributeSafe(page, "[" + MichelinSelectors.GEOLOC_LNG + "]", MichelinSelectors.GEOLOC_LNG)));
        }

        return geoloc;
    }

    private String extractMichelinAward(Page page) {
        String awardText = getTextSafe(page, MichelinSelectors.MICHELIN_AWARD);
        if (awardText == null) {
            String awardClass = getAttributeSafe(page, MichelinSelectors.MICHELIN_AWARD, "class");
            if (awardClass != null) {
                awardText = awardClass;
            }
        }

        if (awardText == null) return null;

        awardText = awardText.toLowerCase();
        if (awardText.contains("3") || awardText.contains("three")) {
            return "THREE_STAR";
        } else if (awardText.contains("2") || awardText.contains("two")) {
            return "TWO_STAR";
        } else if (awardText.contains("1") || awardText.contains("one")) {
            return "ONE_STAR";
        } else if (awardText.contains("bib")) {
            return "BIB_GOURMAND";
        } else if (awardText.contains("plate")) {
            return "PLATE";
        }
        return null;
    }

    @Override
    protected Long extractId(String url) {
        if (url == null) return null;

        // Try to find ID at the end of URL (e.g., restaurant-name-12345)
        Matcher idMatcher = ID_PATTERN.matcher(url);
        if (idMatcher.find()) {
            return parseLongSafe(idMatcher.group(1));
        }

        // Try to find any number in URL
        Matcher numberMatcher = NUMBER_PATTERN.matcher(url);
        if (numberMatcher.find()) {
            return parseLongSafe(numberMatcher.group(1));
        }

        // Generate hash-based ID from URL
        return (long) Math.abs(url.hashCode());
    }
}
