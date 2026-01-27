package org.mesik.crawling.crawler;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.crawler.selector.BlueRibbonSelectors;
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
public class BlueRibbonCrawler extends BaseCrawler {

    private static final Pattern ID_PATTERN = Pattern.compile("/restaurant/(\\d+)");

    public BlueRibbonCrawler(
            BrowserManager browserManager,
            @Value("${crawling.page-delay-ms:2000}") int pageDelayMs) {
        super(browserManager, pageDelayMs);
    }

    @Override
    public CpType getCpType() {
        return CpType.BLUE_RIBBON;
    }

    @Override
    public String getBaseUrl() {
        return BlueRibbonSelectors.BASE_URL;
    }

    @Override
    protected List<String> crawlListPages(Page page) {
        List<String> detailUrls = new ArrayList<>();

        try {
            navigateTo(page, BlueRibbonSelectors.LIST_URL);

            boolean hasNextPage = true;
            int pageNum = 1;

            while (hasNextPage) {
                log.debug("Crawling list page {}", pageNum);

                List<Locator> items = page.locator(BlueRibbonSelectors.RESTAURANT_LINK).all();
                for (Locator item : items) {
                    String href = item.getAttribute("href");
                    if (href != null && href.contains("/restaurant/")) {
                        String fullUrl = href.startsWith("http") ? href : BlueRibbonSelectors.BASE_URL + href;
                        detailUrls.add(fullUrl);
                    }
                }

                Locator nextButton = page.locator(BlueRibbonSelectors.NEXT_PAGE);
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

            // Header Info
            Map<String, Object> headerInfo = new HashMap<>();
            headerInfo.put("nameKR", getTextSafe(page, BlueRibbonSelectors.RESTAURANT_NAME));
            headerInfo.put("ribbonType", extractRibbonType(page));
            rawData.put("headerInfo", headerInfo);

            // Default Info
            Map<String, Object> defaultInfo = new HashMap<>();
            defaultInfo.put("phone", getTextSafe(page, BlueRibbonSelectors.PHONE));
            defaultInfo.put("website", getAttributeSafe(page, BlueRibbonSelectors.WEBSITE, "href"));
            defaultInfo.put("websiteInstagram", getAttributeSafe(page, BlueRibbonSelectors.INSTAGRAM, "href"));
            rawData.put("defaultInfo", defaultInfo);

            // Address (Juso)
            Map<String, Object> juso = new HashMap<>();
            String address = getTextSafe(page, BlueRibbonSelectors.ADDRESS);
            juso.put("roadAddrPart1", address);
            juso.put("siNm", extractProvince(address));
            rawData.put("juso", juso);

            // GPS
            Map<String, Object> gps = new HashMap<>();
            gps.put("latitude", parseDoubleSafe(getAttributeSafe(page, BlueRibbonSelectors.MAP_CONTAINER, BlueRibbonSelectors.LATITUDE_ATTR)));
            gps.put("longitude", parseDoubleSafe(getAttributeSafe(page, BlueRibbonSelectors.MAP_CONTAINER, BlueRibbonSelectors.LONGITUDE_ATTR)));
            rawData.put("gps", gps);

            // Status Info
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("parking", getTextSafe(page, BlueRibbonSelectors.PARKING));
            statusInfo.put("menu", getTextSafe(page, BlueRibbonSelectors.MENU_INFO));
            rawData.put("statusInfo", statusInfo);

            // Food Types
            rawData.put("foodTypes", getAllTextSafe(page, BlueRibbonSelectors.FOOD_TYPE));

            return CrawlResult.success(getCpType(), id, rawData);
        } catch (Exception e) {
            log.error("Error crawling detail page {}: {}", url, e.getMessage());
            return CrawlResult.failure(getCpType(), id, e.getMessage());
        }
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

    private String extractRibbonType(Page page) {
        String ribbonText = getTextSafe(page, BlueRibbonSelectors.RIBBON_TYPE);
        if (ribbonText == null) return null;

        if (ribbonText.contains("3") || ribbonText.contains(BlueRibbonSelectors.RIBBON_THREE)) {
            return "RIBBON_THREE";
        } else if (ribbonText.contains("2") || ribbonText.contains(BlueRibbonSelectors.RIBBON_TWO)) {
            return "RIBBON_TWO";
        } else if (ribbonText.contains("1") || ribbonText.contains(BlueRibbonSelectors.RIBBON_ONE)) {
            return "RIBBON_ONE";
        }
        return null;
    }

    private String extractProvince(String address) {
        if (address == null || address.isBlank()) return null;
        String[] parts = address.split("\\s+");
        if (parts.length > 0) {
            return parts[0];
        }
        return null;
    }
}
