package org.mesik.gateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * Circuit Breaker 및 Retry 설정.
 * 서비스별 Circuit Breaker 및 재시도 정책을 구성합니다.
 */
@Slf4j
@Configuration
public class CircuitBreakerConfiguration {

    /**
     * 기본 서비스용 CircuitBreaker 설정.
     * user-service, restaurant-service, review-service에 적용.
     */
    @Bean
    @Primary
    public CircuitBreakerRegistry defaultCircuitBreakerRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)  // 실패율 50% 이상 시 OPEN
                .waitDurationInOpenState(Duration.ofSeconds(30))  // OPEN 상태 30초 유지
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(10)  // 최근 10개 요청 기준
                .minimumNumberOfCalls(5)  // 최소 5개 요청 후 평가
                .permittedNumberOfCallsInHalfOpenState(3)  // HALF_OPEN 시 3개 요청 허용
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();

        log.info("Creating default CircuitBreakerRegistry: failureRate=50%, waitDuration=30s");
        return CircuitBreakerRegistry.of(config);
    }

    /**
     * AI 서비스용 CircuitBreaker 설정.
     * admin-service, ai-stats-service에 적용 (더 긴 타임아웃, 낮은 임계값).
     */
    @Bean
    public CircuitBreakerRegistry aiCircuitBreakerRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(30)  // 실패율 30% 이상 시 OPEN (AI는 더 민감하게)
                .waitDurationInOpenState(Duration.ofSeconds(60))  // OPEN 상태 60초 유지
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(5)  // 최근 5개 요청 기준
                .minimumNumberOfCalls(3)  // 최소 3개 요청 후 평가
                .permittedNumberOfCallsInHalfOpenState(2)  // HALF_OPEN 시 2개 요청 허용
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .slowCallRateThreshold(50)  // 느린 호출 50% 이상 시 OPEN
                .slowCallDurationThreshold(Duration.ofSeconds(30))  // 30초 이상을 느린 호출로 간주
                .build();

        log.info("Creating AI CircuitBreakerRegistry: failureRate=30%, waitDuration=60s");
        return CircuitBreakerRegistry.of(config);
    }

    /**
     * 서비스별 CircuitBreaker를 생성합니다.
     */
    public CircuitBreaker circuitBreaker(String serviceName, CircuitBreakerRegistry registry) {
        return registry.circuitBreaker(serviceName);
    }

    /**
     * User Service CircuitBreaker
     */
    @Bean
    public CircuitBreaker userServiceCircuitBreaker(CircuitBreakerRegistry defaultCircuitBreakerRegistry) {
        return circuitBreaker("user-service", defaultCircuitBreakerRegistry);
    }

    /**
     * Restaurant Service CircuitBreaker
     */
    @Bean
    public CircuitBreaker restaurantServiceCircuitBreaker(CircuitBreakerRegistry defaultCircuitBreakerRegistry) {
        return circuitBreaker("restaurant-service", defaultCircuitBreakerRegistry);
    }

    /**
     * Review Service CircuitBreaker
     */
    @Bean
    public CircuitBreaker reviewServiceCircuitBreaker(CircuitBreakerRegistry defaultCircuitBreakerRegistry) {
        return circuitBreaker("review-service", defaultCircuitBreakerRegistry);
    }

    /**
     * Admin Service CircuitBreaker
     */
    @Bean
    public CircuitBreaker adminServiceCircuitBreaker(CircuitBreakerRegistry aiCircuitBreakerRegistry) {
        return circuitBreaker("admin-service", aiCircuitBreakerRegistry);
    }

    /**
     * AI Stats Service CircuitBreaker
     */
    @Bean
    public CircuitBreaker aiStatsServiceCircuitBreaker(CircuitBreakerRegistry aiCircuitBreakerRegistry) {
        return circuitBreaker("ai-stats-service", aiCircuitBreakerRegistry);
    }

    /**
     * Retry Registry 설정.
     * Exponential backoff 재시도 정책.
     */
    @Bean
    public RetryRegistry retryRegistry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)  // 최대 3회 시도
                .waitDuration(Duration.ofMillis(500))  // 대기 시간
                .intervalFunction(io.github.resilience4j.core.IntervalFunction.ofExponentialBackoff(
                        Duration.ofMillis(500), 2.0))  // Exponential backoff: 500ms, 2배씩 증가
                .retryOnException(e -> e instanceof java.net.ConnectException ||
                                       e instanceof java.util.concurrent.TimeoutException)
                .build();

        log.info("Creating RetryRegistry: maxAttempts=3, exponentialBackoff=2x");
        return RetryRegistry.of(config);
    }

    /**
     * 기본 Retry 생성
     */
    @Bean
    public Retry defaultRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry("default-retry");
    }
}
