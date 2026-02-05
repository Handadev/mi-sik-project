package org.mesik.adminstatisticsagent.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ClaudeClientConfig {

    private final ClaudeProperties claudeProperties;

    @Bean
    public AnthropicClient anthropicClient() {
        return AnthropicOkHttpClient.builder()
                .apiKey(claudeProperties.getApiKey())
                .maxRetries(0)  // WebFlux 환경에서 sleep interrupt 방지
                .build();
    }
}
