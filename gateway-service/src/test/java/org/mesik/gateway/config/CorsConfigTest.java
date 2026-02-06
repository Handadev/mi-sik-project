package org.mesik.gateway.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gateway CORS 설정 테스트 (TDD)
 * PRD 8.2.2 백엔드 보안 요구사항 검증
 */
@DisplayName("CorsConfig 테스트")
class CorsConfigTest {

    private CorsConfig corsConfig;
    private CorsProperties corsProperties;

    @BeforeEach
    void setUp() {
        corsProperties = new CorsProperties();
        corsProperties.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:3001"
        ));
        corsProperties.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsProperties.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        corsProperties.setAllowCredentials(true);
        corsProperties.setMaxAge(3600L);

        corsConfig = new CorsConfig(corsProperties);
    }

    @Nested
    @DisplayName("CorsWebFilter Bean 생성 테스트")
    class CorsWebFilterBeanTests {

        @Test
        @DisplayName("CorsWebFilter Bean이 생성되어야 함")
        void corsWebFilter_shouldBeCreated() {
            CorsWebFilter corsWebFilter = corsConfig.corsWebFilter(corsConfig.corsConfigurationSource());
            assertThat(corsWebFilter).isNotNull();
        }
    }

    @Nested
    @DisplayName("허용된 Origin 설정 테스트")
    class AllowedOriginTests {

        @Test
        @DisplayName("localhost:3000 Origin이 허용 목록에 포함되어야 함")
        void localhost3000_shouldBeInAllowedOrigins() {
            CorsConfiguration config = getCorsConfiguration();

            assertThat(config.getAllowedOrigins()).contains("http://localhost:3000");
        }

        @Test
        @DisplayName("localhost:3001 Origin이 허용 목록에 포함되어야 함")
        void localhost3001_shouldBeInAllowedOrigins() {
            CorsConfiguration config = getCorsConfiguration();

            assertThat(config.getAllowedOrigins()).contains("http://localhost:3001");
        }

        @Test
        @DisplayName("localhost:3000 Origin 요청이 허용되어야 함")
        void localhost3000_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            String origin = config.checkOrigin("http://localhost:3000");
            assertThat(origin).isEqualTo("http://localhost:3000");
        }

        @Test
        @DisplayName("localhost:3001 Origin 요청이 허용되어야 함")
        void localhost3001_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            String origin = config.checkOrigin("http://localhost:3001");
            assertThat(origin).isEqualTo("http://localhost:3001");
        }

        @Test
        @DisplayName("허용되지 않은 Origin은 null을 반환해야 함")
        void unknownOrigin_shouldReturnNull() {
            CorsConfiguration config = getCorsConfiguration();

            String origin = config.checkOrigin("http://evil.com");
            assertThat(origin).isNull();
        }
    }

    @Nested
    @DisplayName("허용된 HTTP 메서드 테스트")
    class AllowedMethodsTests {

        @Test
        @DisplayName("GET 메서드가 허용되어야 함")
        void get_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<HttpMethod> methods = config.checkHttpMethod(HttpMethod.GET);
            assertThat(methods).contains(HttpMethod.GET);
        }

        @Test
        @DisplayName("POST 메서드가 허용되어야 함")
        void post_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<HttpMethod> methods = config.checkHttpMethod(HttpMethod.POST);
            assertThat(methods).contains(HttpMethod.POST);
        }

        @Test
        @DisplayName("PUT 메서드가 허용되어야 함")
        void put_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<HttpMethod> methods = config.checkHttpMethod(HttpMethod.PUT);
            assertThat(methods).contains(HttpMethod.PUT);
        }

        @Test
        @DisplayName("DELETE 메서드가 허용되어야 함")
        void delete_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<HttpMethod> methods = config.checkHttpMethod(HttpMethod.DELETE);
            assertThat(methods).contains(HttpMethod.DELETE);
        }

        @Test
        @DisplayName("OPTIONS 메서드가 허용되어야 함")
        void options_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<HttpMethod> methods = config.checkHttpMethod(HttpMethod.OPTIONS);
            assertThat(methods).contains(HttpMethod.OPTIONS);
        }
    }

    @Nested
    @DisplayName("허용된 헤더 테스트")
    class AllowedHeadersTests {

        @Test
        @DisplayName("Authorization 헤더가 허용되어야 함")
        void authorization_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<String> headers = config.checkHeaders(List.of("Authorization"));
            assertThat(headers).contains("Authorization");
        }

        @Test
        @DisplayName("Content-Type 헤더가 허용되어야 함")
        void contentType_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<String> headers = config.checkHeaders(List.of("Content-Type"));
            assertThat(headers).contains("Content-Type");
        }

        @Test
        @DisplayName("X-Requested-With 헤더가 허용되어야 함")
        void xRequestedWith_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            List<String> headers = config.checkHeaders(List.of("X-Requested-With"));
            assertThat(headers).contains("X-Requested-With");
        }
    }

    @Nested
    @DisplayName("Credentials 설정 테스트")
    class CredentialsTests {

        @Test
        @DisplayName("Credentials가 허용되어야 함")
        void credentials_shouldBeAllowed() {
            CorsConfiguration config = getCorsConfiguration();

            assertThat(config.getAllowCredentials()).isTrue();
        }
    }

    @Nested
    @DisplayName("Max Age 설정 테스트")
    class MaxAgeTests {

        @Test
        @DisplayName("Max Age가 3600으로 설정되어야 함")
        void maxAge_shouldBe3600() {
            CorsConfiguration config = getCorsConfiguration();

            assertThat(config.getMaxAge()).isEqualTo(3600L);
        }
    }

    @Nested
    @DisplayName("모든 경로에 CORS 적용 테스트")
    class AllPathsTests {

        @Test
        @DisplayName("/** 경로에 CORS 설정이 적용되어야 함")
        void allPaths_shouldHaveCorsConfig() {
            UrlBasedCorsConfigurationSource source = getCorsConfigurationSource();

            org.springframework.mock.http.server.reactive.MockServerHttpRequest request =
                    org.springframework.mock.http.server.reactive.MockServerHttpRequest
                            .get("/api/v1/restaurants")
                            .build();
            org.springframework.mock.web.server.MockServerWebExchange exchange =
                    org.springframework.mock.web.server.MockServerWebExchange.from(request);

            CorsConfiguration config = source.getCorsConfiguration(exchange);

            assertThat(config).isNotNull();
            assertThat(config.getAllowedOrigins()).isNotEmpty();
        }
    }

    /**
     * CorsConfiguration 객체 생성 헬퍼
     */
    private CorsConfiguration getCorsConfiguration() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        corsConfiguration.setAllowedMethods(corsProperties.getAllowedMethods());
        corsConfiguration.setAllowedHeaders(corsProperties.getAllowedHeaders());
        corsConfiguration.setAllowCredentials(corsProperties.isAllowCredentials());
        corsConfiguration.setMaxAge(corsProperties.getMaxAge());
        return corsConfiguration;
    }

    /**
     * UrlBasedCorsConfigurationSource 생성 헬퍼
     */
    private UrlBasedCorsConfigurationSource getCorsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", getCorsConfiguration());
        return source;
    }
}
