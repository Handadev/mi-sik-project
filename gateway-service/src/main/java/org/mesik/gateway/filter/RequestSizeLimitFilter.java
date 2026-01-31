package org.mesik.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.gateway.config.RequestSizeLimitProperties;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

/**
 * 요청 크기 제한 필터
 * PRD 8.2.2 요청 검증 - max request body: 10MB
 *
 * Content-Length 헤더를 기반으로 요청 크기를 검증하고
 * 제한 초과 시 413 Payload Too Large 응답을 반환합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RequestSizeLimitFilter implements WebFilter, Ordered {

    private final RequestSizeLimitProperties properties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public int getOrder() {
        // Rate Limiting 전에 실행 (과도한 요청 조기 차단)
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // GET, HEAD, OPTIONS 요청은 본문이 없으므로 검증 건너뜀
        if (isBodylessMethod(request.getMethod())) {
            return chain.filter(exchange);
        }

        // 예외 경로 확인
        String path = request.getPath().value();
        if (isExcludedPath(path)) {
            log.debug("Request size limit excluded for path: {}", path);
            return chain.filter(exchange);
        }

        // Content-Length 헤더 확인
        long contentLength = request.getHeaders().getContentLength();
        if (contentLength == -1) {
            // Content-Length 헤더가 없으면 검증 건너뜀 (chunked transfer 등)
            return chain.filter(exchange);
        }

        // 크기 제한 검증
        if (contentLength > properties.getMaxRequestSizeBytes()) {
            log.warn("Request size limit exceeded: {} bytes (max: {} bytes), path: {}",
                    contentLength, properties.getMaxRequestSizeBytes(), path);
            return writeErrorResponse(exchange, contentLength);
        }

        return chain.filter(exchange);
    }

    /**
     * 본문이 없는 HTTP 메서드인지 확인
     */
    private boolean isBodylessMethod(HttpMethod method) {
        return method == HttpMethod.GET ||
               method == HttpMethod.HEAD ||
               method == HttpMethod.OPTIONS;
    }

    /**
     * 크기 제한에서 제외된 경로인지 확인
     */
    private boolean isExcludedPath(String path) {
        for (String excludePath : properties.getExcludePaths()) {
            if (pathMatcher.match(excludePath, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 413 Payload Too Large 에러 응답 작성
     */
    private Mono<Void> writeErrorResponse(ServerWebExchange exchange, long contentLength) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.PAYLOAD_TOO_LARGE);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> errorBody = Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.PAYLOAD_TOO_LARGE.value(),
                "error", "Payload Too Large",
                "message", String.format("Request body size (%d bytes) exceeds the maximum allowed size (%d bytes)",
                        contentLength, properties.getMaxRequestSizeBytes()),
                "path", exchange.getRequest().getPath().value()
        );

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorBody);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Failed to write error response", e);
            return response.setComplete();
        }
    }
}
