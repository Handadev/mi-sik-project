package org.mesik.crawling.crawler;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitUntilState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.BrowserManager;
import org.mesik.crawling.domain.CpType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseCrawler {

    protected final BrowserManager browserManager;
    protected final int pageDelayMs;

    public abstract CpType getCpType();

    public abstract String getBaseUrl();

    public List<CrawlResult> crawl() {
        List<CrawlResult> results = new ArrayList<>();
        Page page = null;

        try {
            page = browserManager.createPage();
            log.info("Starting crawl for {}", getCpType());

            List<String> detailUrls = crawlListPages(page);
            log.info("Found {} restaurants to crawl for {}", detailUrls.size(), getCpType());

            for (String url : detailUrls) {
                try {
                    CrawlResult result = crawlDetailPage(page, url);
                    results.add(result);

                    if (pageDelayMs > 0) {
                        Thread.sleep(pageDelayMs);
                    }
                } catch (Exception e) {
                    log.error("Error crawling {}: {}", url, e.getMessage());
                    results.add(CrawlResult.failure(getCpType(), extractId(url), e.getMessage()));
                }
            }

            log.info("Completed crawl for {}: {} results", getCpType(), results.size());
        } catch (Exception e) {
            log.error("Fatal error during crawl for {}: {}", getCpType(), e.getMessage(), e);
        } finally {
            browserManager.closePage(page);
        }

        return results;
    }

    protected abstract List<String> crawlListPages(Page page);

    protected abstract CrawlResult crawlDetailPage(Page page, String url);

    protected abstract Long extractId(String url);

    protected void navigateTo(Page page, String url) {
        log.debug("Navigating to: {}", url);
        page.navigate(url, new Page.NavigateOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE));
    }

    protected String getTextSafe(Page page, String selector) {
        try {
            var locator = page.locator(selector).first();
            if (locator.count() > 0) {
                return locator.textContent().trim();
            }
        } catch (Exception e) {
            log.trace("Selector not found: {}", selector);
        }
        return null;
    }

    protected String getAttributeSafe(Page page, String selector, String attribute) {
        try {
            var locator = page.locator(selector).first();
            if (locator.count() > 0) {
                return locator.getAttribute(attribute);
            }
        } catch (Exception e) {
            log.trace("Selector or attribute not found: {} [{}]", selector, attribute);
        }
        return null;
    }

    protected List<String> getAllTextSafe(Page page, String selector) {
        List<String> texts = new ArrayList<>();
        try {
            var locators = page.locator(selector).all();
            for (var locator : locators) {
                String text = locator.textContent();
                if (text != null && !text.isBlank()) {
                    texts.add(text.trim());
                }
            }
        } catch (Exception e) {
            log.trace("Selectors not found: {}", selector);
        }
        return texts;
    }

    protected List<Map<String, String>> getAllElementsWithAttributes(Page page, String selector, String... attributes) {
        List<Map<String, String>> elements = new ArrayList<>();
        try {
            var locators = page.locator(selector).all();
            for (var locator : locators) {
                java.util.HashMap<String, String> attrs = new java.util.HashMap<>();
                attrs.put("text", locator.textContent());
                for (String attr : attributes) {
                    attrs.put(attr, locator.getAttribute(attr));
                }
                elements.add(attrs);
            }
        } catch (Exception e) {
            log.trace("Selectors not found: {}", selector);
        }
        return elements;
    }

    protected Double parseDoubleSafe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected Long parseLongSafe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
