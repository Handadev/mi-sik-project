package org.mesik.gateway.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeoutException;

/**
 * Gateway 전역 예외 처리기
 * PRD 8.2.2 민감 정보 보호 - 에러 응답 정보 최소화
 *
 * - 프로덕션: 내부 에러 메시지 숨김, 일반적인 메시지 반환
 * - 개발: 상세 에러 메시지 노출 (디버깅용)
 */
@Slf4j
@Order(-1)
@Component
public class GatewayExceptionHandler implements WebExceptionHandler {

    private static final String GENERIC_ERROR_MESSAGE = "요청을 처리하는 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.";
    private static final String SERVICE_UNAVAILABLE_MESSAGE = "서비스가 일시적으로 사용할 수 없습니다. 잠시 후 다시 시도해주세요.";
    private static final String TIMEOUT_MESSAGE = "요청 처리 시간이 초과되었습니다. 잠시 후 다시 시도해주세요.";

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        String path = exchange.getRequest().getPath().value();
        String method = exchange.getRequest().getMethod().name();

        // 로그에는 전체 스택 트레이스 기록 (내부용)
        log.error("Gateway 오류 - {} {}: {}", method, path, ex.getMessage(), ex);

        HttpStatus status = determineHttpStatus(ex);
        String userMessage = getUserFriendlyMessage(ex, status);
        String errorResponse = createErrorResponse(status, userMessage, path);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bytes = errorResponse.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private HttpStatus determineHttpStatus(Throwable ex) {
        if (ex instanceof ResponseStatusException rse) {
            return HttpStatus.valueOf(rse.getStatusCode().value());
        }
        if (ex instanceof ConnectException) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        if (ex instanceof TimeoutException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /**
     * 사용자 친화적인 에러 메시지 생성
     * 프로덕션에서는 내부 에러 정보를 숨기고 일반적인 메시지 반환
     */
    private String getUserFriendlyMessage(Throwable ex, HttpStatus status) {
        // 개발 환경에서는 상세 메시지 노출 (디버깅용)
        if (isDevEnvironment()) {
            return ex.getMessage() != null ? ex.getMessage() : GENERIC_ERROR_MESSAGE;
        }

        // 프로덕션: 사용자 친화적 메시지만 반환
        if (ex instanceof ResponseStatusException) {
            // ResponseStatusException은 의도적으로 설정된 메시지이므로 노출
            return ex.getMessage();
        }

        // 타임아웃
        if (ex instanceof TimeoutException || status == HttpStatus.GATEWAY_TIMEOUT) {
            return TIMEOUT_MESSAGE;
        }

        // 서비스 연결 불가
        if (ex instanceof ConnectException || status == HttpStatus.SERVICE_UNAVAILABLE) {
            return SERVICE_UNAVAILABLE_MESSAGE;
        }

        // 그 외 내부 에러는 일반 메시지로 대체
        return GENERIC_ERROR_MESSAGE;
    }

    private boolean isDevEnvironment() {
        return "dev".equalsIgnoreCase(activeProfile) ||
               "local".equalsIgnoreCase(activeProfile) ||
               "test".equalsIgnoreCase(activeProfile);
    }

    private String createErrorResponse(HttpStatus status, String message, String path) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // JSON 특수 문자 이스케이프
        String escapedMessage = message != null
                ? message.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                : GENERIC_ERROR_MESSAGE;

        return String.format(
                """
                {
                    "timestamp": "%s",
                    "status": %d,
                    "error": "%s",
                    "message": "%s",
                    "path": "%s"
                }
                """,
                timestamp,
                status.value(),
                status.getReasonPhrase(),
                escapedMessage,
                path
        );
    }
}
