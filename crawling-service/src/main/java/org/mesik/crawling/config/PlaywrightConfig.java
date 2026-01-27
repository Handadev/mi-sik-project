package org.mesik.crawling.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(PlaywrightProperties.class)
public class PlaywrightConfig {

    private final PlaywrightProperties properties;

    @Bean(destroyMethod = "close")
    public Playwright playwright() {
        log.info("Initializing Playwright...");
        return Playwright.create();
    }

    @Bean(destroyMethod = "close")
    public Browser browser(Playwright playwright) {
        log.info("Launching browser: type={}, headless={}",
                properties.getBrowser().getType(),
                properties.getBrowser().isHeadless());

        BrowserType browserType = getBrowserType(playwright);
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(properties.getBrowser().isHeadless());

        return browserType.launch(options);
    }

    private BrowserType getBrowserType(Playwright playwright) {
        return switch (properties.getBrowser().getType().toLowerCase()) {
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> playwright.chromium();
        };
    }
}
