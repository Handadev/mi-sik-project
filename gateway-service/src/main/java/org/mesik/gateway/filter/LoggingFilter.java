package org.mesik.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String requestId = request.getId();
        String method = request.getMethod().name();
        String path = request.getPath().value();
        Instant startTime = Instant.now();

        log.info("[{}] {} {} - 요청 시작", requestId, method, path);

        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    long duration = Instant.now().toEpochMilli() - startTime.toEpochMilli();
                    int statusCode = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode().value()
                            : 0;
                    log.info("[{}] {} {} - 응답: {} ({}ms)", requestId, method, path, statusCode, duration);
                })
                .doOnError(throwable -> {
                    long duration = Instant.now().toEpochMilli() - startTime.toEpochMilli();
                    log.error("[{}] {} {} - 오류: {} ({}ms)", requestId, method, path, throwable.getMessage(), duration);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
