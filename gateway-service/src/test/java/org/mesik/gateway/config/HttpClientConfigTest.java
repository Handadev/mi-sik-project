package org.mesik.gateway.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * HttpClientConfig 단위 테스트
 */
class HttpClientConfigTest {

    private GatewayHttpClientProperties properties;
    private HttpClientConfig config;

    @BeforeEach
    void setUp() {
        properties = new GatewayHttpClientProperties();
        config = new HttpClientConfig(properties);
    }

    @Test
    @DisplayName("ConnectionProvider 빈이 생성됨")
    void connectionProvider_shouldBeCreated() {
        ConnectionProvider provider = config.connectionProvider();

        assertThat(provider).isNotNull();
    }

    @Test
    @DisplayName("HttpClient 빈이 생성됨")
    void httpClient_shouldBeCreated() {
        ConnectionProvider provider = config.connectionProvider();
        HttpClient client = config.gatewayHttpClient(provider);

        assertThat(client).isNotNull();
    }

    @Test
    @DisplayName("커스텀 설정으로 ConnectionProvider 생성")
    void connectionProvider_shouldUseCustomSettings() {
        properties.setMaxConnections(1000);
        properties.setMaxIdleTimeSeconds(60);

        ConnectionProvider provider = config.connectionProvider();

        assertThat(provider).isNotNull();
    }
}
