package org.mesik.crawling.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BrowserManager {

    private final Browser browser;
    private final PlaywrightProperties properties;

    public Page createPage() {
        log.debug("Creating new browser page...");

        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setUserAgent(properties.getUserAgent())
                .setViewportSize(1920, 1080);

        BrowserContext context = browser.newContext(contextOptions);
        Page page = context.newPage();

        page.setDefaultNavigationTimeout(properties.getTimeout().getNavigation());
        page.setDefaultTimeout(properties.getTimeout().getElement());

        return page;
    }

    public void closePage(Page page) {
        if (page != null) {
            try {
                BrowserContext context = page.context();
                page.close();
                if (context != null) {
                    context.close();
                }
                log.debug("Browser page closed successfully");
            } catch (Exception e) {
                log.warn("Error closing browser page: {}", e.getMessage());
            }
        }
    }
}
