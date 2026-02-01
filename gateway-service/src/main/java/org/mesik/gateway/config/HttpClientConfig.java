package org.mesik.gateway.config;

import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;

/**
 * HTTP 클라이언트 설정.
 * 커넥션 풀 및 타임아웃 설정을 구성합니다.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class HttpClientConfig {

    private final GatewayHttpClientProperties properties;

    /**
     * 커넥션 풀 프로바이더를 생성합니다.
     */
    @Bean
    public ConnectionProvider connectionProvider() {
        log.info("Configuring ConnectionProvider: maxConnections={}, maxIdleTime={}s",
                properties.getMaxConnections(), properties.getMaxIdleTimeSeconds());

        return ConnectionProvider.builder("gateway-connection-pool")
                .maxConnections(properties.getMaxConnections())
                .maxIdleTime(Duration.ofSeconds(properties.getMaxIdleTimeSeconds()))
                .pendingAcquireMaxCount(properties.getMaxConnections() * 2)
                .pendingAcquireTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()))
                .evictInBackground(Duration.ofSeconds(30))
                .build();
    }

    /**
     * Gateway용 HttpClient를 생성합니다.
     */
    @Bean
    public HttpClient gatewayHttpClient(ConnectionProvider connectionProvider) {
        log.info("Configuring HttpClient: connectTimeout={}ms, responseTimeout={}ms",
                properties.getConnectTimeoutMs(), properties.getResponseTimeoutMs());

        return HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(properties.getResponseTimeoutMs()))
                .doOnConnected(conn ->
                        conn.addHandlerLast(new io.netty.handler.timeout.ReadTimeoutHandler(properties.getReadTimeoutSeconds()))
                            .addHandlerLast(new io.netty.handler.timeout.WriteTimeoutHandler(properties.getWriteTimeoutSeconds()))
                )
                .compress(true)
                .keepAlive(true);
    }
}
