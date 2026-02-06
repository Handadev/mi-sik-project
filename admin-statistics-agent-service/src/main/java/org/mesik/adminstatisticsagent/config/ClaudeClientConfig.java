package org.mesik.adminstatisticsagent.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.Timeout;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class ClaudeClientConfig {

    private final ClaudeProperties claudeProperties;

    @Bean
    public AnthropicClient anthropicClient() {
        Duration apiTimeout = claudeProperties.getTimeout();

        return AnthropicOkHttpClient.builder()
                .apiKey(claudeProperties.getApiKey())
                .maxRetries(0)  // WebFlux 환경에서 sleep interrupt 방지
                .timeout(Timeout.builder()
                        .connect(Duration.ofSeconds(10))
                        .read(apiTimeout)
                        .write(Duration.ofSeconds(30))
                        .request(apiTimeout)
                        .build())
                .build();
    }
}
