package org.mesik.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Gateway 라우트 설정
 * Spring Cloud Gateway 2025.1.0 호환
 */
@Slf4j
@Configuration
public class RouteConfig {

    @Value("${USER_SERVICE_HOST:localhost}")
    private String userServiceHost;

    @Value("${USER_SERVICE_PORT:8081}")
    private String userServicePort;

    @Value("${RESTAURANT_SERVICE_HOST:localhost}")
    private String restaurantServiceHost;

    @Value("${RESTAURANT_SERVICE_PORT:8082}")
    private String restaurantServicePort;

    @Value("${REVIEW_SERVICE_HOST:localhost}")
    private String reviewServiceHost;

    @Value("${REVIEW_SERVICE_PORT:8083}")
    private String reviewServicePort;

    @Value("${ADMIN_SERVICE_HOST:localhost}")
    private String adminServiceHost;

    @Value("${ADMIN_SERVICE_PORT:8084}")
    private String adminServicePort;

    @Value("${STATS_SERVICE_HOST:localhost}")
    private String statsServiceHost;

    @Value("${STATS_SERVICE_PORT:8085}")
    private String statsServicePort;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        String userServiceUri = "http://" + userServiceHost + ":" + userServicePort;
        String restaurantServiceUri = "http://" + restaurantServiceHost + ":" + restaurantServicePort;
        String reviewServiceUri = "http://" + reviewServiceHost + ":" + reviewServicePort;
        String adminServiceUri = "http://" + adminServiceHost + ":" + adminServicePort;
        String statsServiceUri = "http://" + statsServiceHost + ":" + statsServicePort;

        log.info("Configuring routes:");
        log.info("  User Service: {}", userServiceUri);
        log.info("  Restaurant Service: {}", restaurantServiceUri);
        log.info("  Review Service: {}", reviewServiceUri);
        log.info("  Admin Service: {}", adminServiceUri);
        log.info("  Stats Service: {}", statsServiceUri);

        return builder.routes()
                // User Service - 인증
                .route("user-auth", r -> r
                        .path("/api/v1/auth/**")
                        .uri(userServiceUri))

                // User Service - 사용자 관리
                .route("user-service", r -> r
                        .path("/api/v1/users/**")
                        .uri(userServiceUri))

                // Review Service - 레스토랑별 리뷰 (restaurant-service보다 먼저 정의해야 함)
                .route("restaurant-reviews", r -> r
                        .path("/api/v1/restaurants/*/reviews/**")
                        .uri(reviewServiceUri))

                // Restaurant Service
                .route("restaurant-service", r -> r
                        .path("/api/v1/restaurants/**")
                        .uri(restaurantServiceUri))

                // Review Service
                .route("review-service", r -> r
                        .path("/api/v1/reviews/**")
                        .uri(reviewServiceUri))

                // Admin Service - 인증
                .route("admin-auth", r -> r
                        .path("/api/v1/admin/auth/**")
                        .uri(adminServiceUri))

                // Admin Service
                .route("admin-service", r -> r
                        .path("/api/v1/admin/**")
                        .uri(adminServiceUri))

                // Admin Statistics Agent Service - AI 통계
                .route("ai-stats-service", r -> r
                        .path("/api/v1/ai-stats/**")
                        .uri(statsServiceUri))

                // Admin Statistics Agent Service - 기본 통계
                .route("statistics-service", r -> r
                        .path("/api/v1/statistics/**")
                        .uri(statsServiceUri))

                .build();
    }
}
