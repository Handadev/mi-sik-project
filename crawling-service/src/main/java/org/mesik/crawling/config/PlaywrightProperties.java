package org.mesik.crawling.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "playwright")
public class PlaywrightProperties {

    private Browser browser = new Browser();
    private Timeout timeout = new Timeout();
    private String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";

    @Getter
    @Setter
    public static class Browser {
        private boolean headless = true;
        private String type = "chromium";
    }

    @Getter
    @Setter
    public static class Timeout {
        private int navigation = 30000;
        private int element = 10000;
    }
}
