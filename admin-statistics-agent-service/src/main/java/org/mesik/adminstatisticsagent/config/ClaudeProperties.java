package org.mesik.adminstatisticsagent.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "claude")
public class ClaudeProperties {

    private String apiKey;
    private String model = "claude-sonnet-4-20250514";
    private int maxTokens = 4096;
    private Duration timeout = Duration.ofSeconds(30);
    private RateLimit rateLimit = new RateLimit();

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Getter
    @Setter
    public static class RateLimit {
        private int requestsPerMinute = 10;
    }
}
