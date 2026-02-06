package org.mesik.gateway.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * GatewayHttpClientProperties 단위 테스트
 */
class GatewayHttpClientPropertiesTest {

    @Test
    @DisplayName("기본값이 올바르게 설정됨")
    void defaultValues_shouldBeCorrect() {
        GatewayHttpClientProperties properties = new GatewayHttpClientProperties();

        assertThat(properties.getMaxConnections()).isEqualTo(500);
        assertThat(properties.getMaxIdleTimeSeconds()).isEqualTo(30);
        assertThat(properties.getConnectTimeoutMs()).isEqualTo(3000);
        assertThat(properties.getResponseTimeoutMs()).isEqualTo(5000);
        assertThat(properties.getReadTimeoutSeconds()).isEqualTo(10);
        assertThat(properties.getWriteTimeoutSeconds()).isEqualTo(10);
    }

    @Test
    @DisplayName("값 설정이 올바르게 동작함")
    void setters_shouldWorkCorrectly() {
        GatewayHttpClientProperties properties = new GatewayHttpClientProperties();

        properties.setMaxConnections(1000);
        properties.setMaxIdleTimeSeconds(60);
        properties.setConnectTimeoutMs(5000);
        properties.setResponseTimeoutMs(10000);
        properties.setReadTimeoutSeconds(20);
        properties.setWriteTimeoutSeconds(20);

        assertThat(properties.getMaxConnections()).isEqualTo(1000);
        assertThat(properties.getMaxIdleTimeSeconds()).isEqualTo(60);
        assertThat(properties.getConnectTimeoutMs()).isEqualTo(5000);
        assertThat(properties.getResponseTimeoutMs()).isEqualTo(10000);
        assertThat(properties.getReadTimeoutSeconds()).isEqualTo(20);
        assertThat(properties.getWriteTimeoutSeconds()).isEqualTo(20);
    }
}
