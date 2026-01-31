package org.mesik.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.gateway.config.RequestSizeLimitProperties;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 요청 크기 제한 필터 테스트 (TDD)
 * PRD 8.2.2 요청 검증 - max request body: 10MB
 */
@DisplayName("RequestSizeLimitFilter 테스트")
class RequestSizeLimitFilterTest {

    private RequestSizeLimitFilter requestSizeLimitFilter;
    private RequestSizeLimitProperties properties;

    @BeforeEach
    void setUp() {
        properties = new RequestSizeLimitProperties();
        properties.setMaxRequestSizeBytes(10 * 1024 * 1024); // 10MB
        properties.setExcludePaths(new String[]{"/api/v1/reviews/images/**"});

        requestSizeLimitFilter = new RequestSizeLimitFilter(properties);
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    @Nested
    @DisplayName("Content-Length 기반 검증 테스트")
    class ContentLengthValidationTests {

        @Test
        @DisplayName("10MB 이하 요청은 허용되어야 함")
        void requestUnder10MB_shouldBeAllowed() {
            // 1KB 요청
            long contentLength = 1024;

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }

        @Test
        @DisplayName("정확히 10MB 요청은 허용되어야 함")
        void requestExactly10MB_shouldBeAllowed() {
            long contentLength = 10 * 1024 * 1024; // 10MB

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }

        @Test
        @DisplayName("10MB 초과 요청은 413 Payload Too Large 반환")
        void requestOver10MB_shouldReturn413() {
            long contentLength = 10 * 1024 * 1024 + 1; // 10MB + 1 byte

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }

        @Test
        @DisplayName("100MB 요청은 413 반환")
        void request100MB_shouldReturn413() {
            long contentLength = 100 * 1024 * 1024; // 100MB

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/restaurants")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }
    }

    @Nested
    @DisplayName("GET 요청 테스트")
    class GetRequestTests {

        @Test
        @DisplayName("GET 요청은 Content-Length 검증 건너뛰어야 함")
        void getRequest_shouldSkipValidation() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }
    }

    @Nested
    @DisplayName("예외 경로 테스트")
    class ExcludePathTests {

        @Test
        @DisplayName("이미지 업로드 경로는 크기 제한에서 제외되어야 함")
        void imageUploadPath_shouldBeExcluded() {
            long contentLength = 50 * 1024 * 1024; // 50MB

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews/images/upload")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            // 예외 경로이므로 413이 아니어야 함
            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }
    }

    @Nested
    @DisplayName("Content-Length 헤더 없는 요청 테스트")
    class NoContentLengthTests {

        @Test
        @DisplayName("Content-Length 헤더가 없는 POST 요청도 허용되어야 함")
        void postWithoutContentLength_shouldBeAllowed() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            // Content-Length 없으면 체크 건너뜀 (스트리밍 요청 등)
            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        }
    }

    @Nested
    @DisplayName("에러 응답 포맷 테스트")
    class ErrorResponseTests {

        @Test
        @DisplayName("413 에러 응답에 Content-Type: application/json 헤더가 포함되어야 함")
        void error413_shouldHaveJsonContentType() {
            long contentLength = 20 * 1024 * 1024; // 20MB

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(requestSizeLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
            assertThat(exchange.getResponse().getHeaders().getContentType())
                    .isEqualTo(MediaType.APPLICATION_JSON);
        }
    }
}
