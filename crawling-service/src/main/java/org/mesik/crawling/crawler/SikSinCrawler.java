package org.mesik.crawling.crawler;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.crawler.selector.SikSinSelectors;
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
public class SikSinCrawler extends BaseCrawler {

    private static final Pattern ID_PATTERN = Pattern.compile("/P/(\\d+)");

    public SikSinCrawler(
            BrowserManager browserManager,
            @Value("${crawling.page-delay-ms:2000}") int pageDelayMs) {
        super(browserManager, pageDelayMs);
    }

    @Override
    public CpType getCpType() {
        return CpType.SIK_SIN;
    }

    @Override
    public String getBaseUrl() {
        return SikSinSelectors.BASE_URL;
    }

    @Override
    protected List<String> crawlListPages(Page page) {
        List<String> detailUrls = new ArrayList<>();

        try {
            navigateTo(page, SikSinSelectors.LIST_URL);

            boolean hasNextPage = true;
            int pageNum = 1;

            while (hasNextPage) {
                log.debug("Crawling list page {}", pageNum);

                List<Locator> items = page.locator(SikSinSelectors.RESTAURANT_LINK).all();
                for (Locator item : items) {
                    String href = item.getAttribute("href");
                    if (href != null && href.contains("/P/")) {
                        String fullUrl = href.startsWith("http") ? href : SikSinSelectors.BASE_URL + href;
                        detailUrls.add(fullUrl);
                    }
                }

                Locator nextButton = page.locator(SikSinSelectors.NEXT_PAGE);
                if (nextButton.count() > 0 && nextButton.isEnabled()) {
                    nextButton.click();
                    page.waitForLoadState();
                    pageNum++;
                    Thread.sleep(pageDelayMs);
                } else {
                    hasNextPage = false;
                }
            }
        } catch (Exception e) {
            log.error("Error crawling list pages: {}", e.getMessage());
        }

        return detailUrls;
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
            rawData.put("pname", getTextSafe(page, SikSinSelectors.RESTAURANT_NAME));
            rawData.put("addr", getTextSafe(page, SikSinSelectors.ADDRESS_JIBUN));
            rawData.put("addr2", getTextSafe(page, SikSinSelectors.ADDRESS_ROAD));

            // Coordinates
            rawData.put("lat", parseDoubleSafe(getAttributeSafe(page, SikSinSelectors.LATITUDE, "value")));
            rawData.put("lng", parseDoubleSafe(getAttributeSafe(page, SikSinSelectors.LONGITUDE, "value")));

            // Scores
            rawData.put("bestOrd", parseLongSafe(getTextSafe(page, SikSinSelectors.BEST_ORD)));
            rawData.put("score", parseDoubleSafe(getTextSafe(page, SikSinSelectors.USER_SCORE)));

            // Category
            rawData.put("hpSchCateNm", getTextSafe(page, SikSinSelectors.FOOD_TYPE));

            // Parking/Valet
            String parkingText = getTextSafe(page, SikSinSelectors.PARKING);
            rawData.put("parkingYn", parkingText != null && parkingText.contains("가능") ? "Y" : "N");

            String valetText = getTextSafe(page, SikSinSelectors.VALET);
            rawData.put("valletYn", valetText != null && valetText.contains("가능") ? "Y" : "N");

            // Province
            rawData.put("province", extractProvince(rawData.get("addr2")));

            // Menu
            List<Map<String, Object>> menus = new ArrayList<>();
            List<Locator> menuItems = page.locator(SikSinSelectors.MENU_ITEM).all();
            for (Locator menuItem : menuItems) {
                Map<String, Object> menu = new HashMap<>();
                menu.put("menuNm", getTextSafe(menuItem, SikSinSelectors.MENU_NAME));
                menu.put("price", parseLongSafe(getTextSafe(menuItem, SikSinSelectors.MENU_PRICE)));
                if (menu.get("menuNm") != null) {
                    menus.add(menu);
                }
            }
            rawData.put("menu", menus);

            return CrawlResult.success(getCpType(), id, rawData);
        } catch (Exception e) {
            log.error("Error crawling detail page {}: {}", url, e.getMessage());
            return CrawlResult.failure(getCpType(), id, e.getMessage());
        }
    }

    private String getTextSafe(Locator parent, String selector) {
        try {
            var locator = parent.locator(selector).first();
            if (locator.count() > 0) {
                return locator.textContent().trim();
            }
        } catch (Exception e) {
            log.trace("Selector not found in parent: {}", selector);
        }
        return null;
    }

    @Override
    protected Long extractId(String url) {
        if (url == null) return null;
        Matcher matcher = ID_PATTERN.matcher(url);
        if (matcher.find()) {
            return parseLongSafe(matcher.group(1));
        }
        return null;
    }

    private String extractProvince(Object address) {
        if (address == null) return null;
        String addr = address.toString();
        if (addr.isBlank()) return null;
        String[] parts = addr.split("\\s+");
        if (parts.length > 0) {
            return parts[0];
        }
        return null;
    }
}
