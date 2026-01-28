package org.mesik.adminstatisticsagent.config;

import com.anthropic.client.AnthropicClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = ClaudeClientConfigTest.TestConfig.class)
@TestPropertySource(properties = {
        "claude.api-key=test-api-key-for-client-test",
        "claude.model=claude-sonnet-4-20250514",
        "claude.max-tokens=4096",
        "claude.timeout=30s"
})
class ClaudeClientConfigTest {

    @EnableConfigurationProperties(ClaudeProperties.class)
    @Import(ClaudeClientConfig.class)
    static class TestConfig {
    }

    @Autowired
    private AnthropicClient anthropicClient;

    @Autowired
    private ClaudeProperties claudeProperties;

    @Test
    @DisplayName("AnthropicClient Bean이 정상적으로 생성된다")
    void shouldCreateAnthropicClientBean() {
        assertThat(anthropicClient).isNotNull();
    }

    @Test
    @DisplayName("ClaudeProperties 설정값이 정상적으로 주입된다")
    void shouldInjectClaudeProperties() {
        assertThat(claudeProperties.getApiKey()).isEqualTo("test-api-key-for-client-test");
        assertThat(claudeProperties.getModel()).isEqualTo("claude-sonnet-4-20250514");
    }
}
