package org.mesik.adminstatisticsagent.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = ClaudePropertiesTest.TestConfig.class)
@TestPropertySource(properties = {
        "claude.api-key=test-api-key",
        "claude.model=claude-sonnet-4-20250514",
        "claude.max-tokens=4096",
        "claude.timeout=30s",
        "claude.rate-limit.requests-per-minute=10"
})
class ClaudePropertiesTest {

    @EnableConfigurationProperties(ClaudeProperties.class)
    static class TestConfig {
    }

    @Autowired
    private ClaudeProperties claudeProperties;

    @Test
    @DisplayName("Claude API 키가 정상적으로 바인딩된다")
    void shouldBindApiKey() {
        assertThat(claudeProperties.getApiKey()).isEqualTo("test-api-key");
    }

    @Test
    @DisplayName("Claude 모델명이 정상적으로 바인딩된다")
    void shouldBindModel() {
        assertThat(claudeProperties.getModel()).isEqualTo("claude-sonnet-4-20250514");
    }

    @Test
    @DisplayName("최대 토큰 수가 정상적으로 바인딩된다")
    void shouldBindMaxTokens() {
        assertThat(claudeProperties.getMaxTokens()).isEqualTo(4096);
    }

    @Test
    @DisplayName("타임아웃이 정상적으로 바인딩된다")
    void shouldBindTimeout() {
        assertThat(claudeProperties.getTimeout()).isEqualTo(Duration.ofSeconds(30));
    }

    @Test
    @DisplayName("Rate limit 설정이 정상적으로 바인딩된다")
    void shouldBindRateLimit() {
        assertThat(claudeProperties.getRateLimit()).isNotNull();
        assertThat(claudeProperties.getRateLimit().getRequestsPerMinute()).isEqualTo(10);
    }

    @Test
    @DisplayName("API 키가 설정되었는지 확인할 수 있다")
    void shouldCheckIfApiKeyIsConfigured() {
        assertThat(claudeProperties.isConfigured()).isTrue();
    }
}
