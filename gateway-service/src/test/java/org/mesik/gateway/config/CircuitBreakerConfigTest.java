package org.mesik.gateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CircuitBreakerConfiguration 단위 테스트
 */
class CircuitBreakerConfigTest {

    private CircuitBreakerConfiguration config;

    @BeforeEach
    void setUp() {
        config = new CircuitBreakerConfiguration();
    }

    @Nested
    @DisplayName("CircuitBreaker Registry 테스트")
    class CircuitBreakerRegistryTests {

        @Test
        @DisplayName("기본 서비스용 CircuitBreakerRegistry 생성")
        void defaultCircuitBreakerRegistry_shouldBeCreated() {
            CircuitBreakerRegistry registry = config.defaultCircuitBreakerRegistry();

            assertThat(registry).isNotNull();
        }

        @Test
        @DisplayName("AI 서비스용 CircuitBreakerRegistry 생성")
        void aiCircuitBreakerRegistry_shouldBeCreated() {
            CircuitBreakerRegistry registry = config.aiCircuitBreakerRegistry();

            assertThat(registry).isNotNull();
        }
    }

    @Nested
    @DisplayName("개별 CircuitBreaker 테스트")
    class IndividualCircuitBreakerTests {

        @Test
        @DisplayName("user-service CircuitBreaker 생성")
        void userServiceCircuitBreaker_shouldBeCreated() {
            CircuitBreakerRegistry registry = config.defaultCircuitBreakerRegistry();
            CircuitBreaker cb = config.circuitBreaker("user-service", registry);

            assertThat(cb).isNotNull();
            assertThat(cb.getName()).isEqualTo("user-service");
        }

        @Test
        @DisplayName("restaurant-service CircuitBreaker 생성")
        void restaurantServiceCircuitBreaker_shouldBeCreated() {
            CircuitBreakerRegistry registry = config.defaultCircuitBreakerRegistry();
            CircuitBreaker cb = config.circuitBreaker("restaurant-service", registry);

            assertThat(cb).isNotNull();
            assertThat(cb.getName()).isEqualTo("restaurant-service");
        }

        @Test
        @DisplayName("review-service CircuitBreaker 생성")
        void reviewServiceCircuitBreaker_shouldBeCreated() {
            CircuitBreakerRegistry registry = config.defaultCircuitBreakerRegistry();
            CircuitBreaker cb = config.circuitBreaker("review-service", registry);

            assertThat(cb).isNotNull();
            assertThat(cb.getName()).isEqualTo("review-service");
        }

        @Test
        @DisplayName("ai-stats-service CircuitBreaker는 AI 설정 사용")
        void aiStatsServiceCircuitBreaker_shouldUseAiConfig() {
            CircuitBreakerRegistry aiRegistry = config.aiCircuitBreakerRegistry();
            CircuitBreaker cb = config.circuitBreaker("ai-stats-service", aiRegistry);

            assertThat(cb).isNotNull();
            assertThat(cb.getName()).isEqualTo("ai-stats-service");
        }
    }

    @Nested
    @DisplayName("CircuitBreaker 설정 검증")
    class CircuitBreakerConfigurationTests {

        @Test
        @DisplayName("기본 서비스 실패 비율 임계값 50%")
        void defaultService_failureRateThreshold_shouldBe50() {
            CircuitBreakerRegistry registry = config.defaultCircuitBreakerRegistry();
            CircuitBreaker cb = registry.circuitBreaker("test-service");

            float threshold = cb.getCircuitBreakerConfig().getFailureRateThreshold();
            assertThat(threshold).isEqualTo(50.0f);
        }

        @Test
        @DisplayName("AI 서비스 실패 비율 임계값 30%")
        void aiService_failureRateThreshold_shouldBe30() {
            CircuitBreakerRegistry registry = config.aiCircuitBreakerRegistry();
            CircuitBreaker cb = registry.circuitBreaker("test-ai-service");

            float threshold = cb.getCircuitBreakerConfig().getFailureRateThreshold();
            assertThat(threshold).isEqualTo(30.0f);
        }
    }

    @Nested
    @DisplayName("Retry Registry 테스트")
    class RetryRegistryTests {

        @Test
        @DisplayName("RetryRegistry 생성")
        void retryRegistry_shouldBeCreated() {
            RetryRegistry registry = config.retryRegistry();

            assertThat(registry).isNotNull();
        }
    }
}
