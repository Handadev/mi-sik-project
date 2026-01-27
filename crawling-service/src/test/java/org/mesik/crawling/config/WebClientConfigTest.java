package org.mesik.crawling.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("WebClientConfig 테스트")
class WebClientConfigTest {

    @Test
    @DisplayName("WebClient Bean이 생성되어야 한다")
    void shouldCreateWebClientBean() {
        WebClientConfig config = new WebClientConfig();

        WebClient webClient = config.webClient();

        assertThat(webClient).isNotNull();
    }
}
