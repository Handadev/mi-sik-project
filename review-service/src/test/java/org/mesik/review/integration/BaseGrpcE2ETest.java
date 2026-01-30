package org.mesik.review.integration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * gRPC E2E 테스트 기반 클래스.
 * <p>
 * review-service에서 restaurant-service로의 gRPC 통신을 테스트합니다.
 * Testcontainers를 사용하여 MariaDB를 설정하고,
 * Mock restaurant-service gRPC 서버를 동적 포트로 시작합니다.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("e2e-test")
public abstract class BaseGrpcE2ETest {

    // MariaDB 컨테이너 (review-service용)
    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariaDB = new MariaDBContainer<>("mariadb:11.4")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    // Mock restaurant-service gRPC 서버
    protected static io.grpc.Server mockGrpcServer;
    protected static int mockGrpcPort;
    protected static ManagedChannel grpcChannel;

    // 성공/실패 제어를 위한 원자적 상태
    protected static AtomicBoolean restaurantUpdateSuccess = new AtomicBoolean(true);
    protected static AtomicReference<RuntimeException> simulatedError = new AtomicReference<>(null);

    @Autowired
    protected DatabaseClient databaseClient;

    /**
     * Mock RatingService gRPC 서버 구현 (테스트 전용)
     */
    static class MockRatingServiceGrpcServer extends ReactorRatingServiceGrpc.RatingServiceImplBase {
        @Override
        public Mono<UpdateRatingResponse> updateRestaurantRating(Mono<UpdateRatingRequest> request) {
            return request.flatMap(req -> {
                RuntimeException error = simulatedError.get();
                if (error != null) {
                    return Mono.error(error);
                }

                boolean success = restaurantUpdateSuccess.get();
                return Mono.just(UpdateRatingResponse.newBuilder()
                        .setSuccess(success)
                        .setErrorMessage(success ? "" : "Restaurant not found")
                        .build());
            });
        }
    }

    @BeforeAll
    static void startMockGrpcServer() throws Exception {
        // Mock gRPC 서버 시작 (동적 포트)
        MockRatingServiceGrpcServer mockService = new MockRatingServiceGrpcServer();

        mockGrpcServer = io.grpc.ServerBuilder.forPort(0)  // 동적 포트
                .addService(mockService)
                .build()
                .start();

        mockGrpcPort = mockGrpcServer.getPort();

        // gRPC 채널 생성 (테스트용)
        grpcChannel = ManagedChannelBuilder.forAddress("localhost", mockGrpcPort)
                .usePlaintext()
                .build();

        System.out.println("[E2E Test] Mock gRPC server started on port: " + mockGrpcPort);
    }

    @AfterAll
    static void stopMockGrpcServer() {
        if (grpcChannel != null) {
            grpcChannel.shutdownNow();
        }
        if (mockGrpcServer != null) {
            mockGrpcServer.shutdownNow();
        }
        System.out.println("[E2E Test] Mock gRPC server stopped");
    }

    @DynamicPropertySource
    static void configureGrpc(DynamicPropertyRegistry registry) {
        // Mock gRPC 서버의 동적 포트를 설정
        // 주의: @BeforeAll보다 먼저 호출되므로 포트 0을 기본값으로 사용
        // 실제 포트는 DynamicPropertySource가 호출된 시점에는 알 수 없음
        // 따라서 DynamicPropertySource 대신 TestPropertySource나 직접 Bean 주입 필요

        // 이 문제를 해결하기 위해 먼저 서버를 시작
        if (mockGrpcServer == null) {
            try {
                startMockGrpcServer();
            } catch (Exception e) {
                throw new RuntimeException("Failed to start mock gRPC server", e);
            }
        }

        registry.add("spring.grpc.client.channels.restaurant-service.address",
                () -> "static://localhost:" + mockGrpcPort);
    }

    @AfterEach
    void resetMockState() {
        // 각 테스트 후 상태 초기화
        restaurantUpdateSuccess.set(true);
        simulatedError.set(null);
    }

    /**
     * 테스트용 리뷰 테이블 초기화
     */
    protected Mono<Void> initializeDatabase() {
        return databaseClient.sql("""
                CREATE TABLE IF NOT EXISTS reviews (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    restaurant_id VARCHAR(50) NOT NULL,
                    rating TINYINT NOT NULL,
                    content TEXT,
                    visit_date DATE,
                    like_count INT DEFAULT 0,
                    status VARCHAR(20) DEFAULT 'ACTIVE',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """)
                .fetch().rowsUpdated()
                .then(databaseClient.sql("DELETE FROM reviews").fetch().rowsUpdated())
                .then();
    }

    /**
     * Mock restaurant-service가 성공을 반환하도록 설정
     */
    protected void setRestaurantServiceSuccess() {
        restaurantUpdateSuccess.set(true);
        simulatedError.set(null);
    }

    /**
     * Mock restaurant-service가 실패를 반환하도록 설정
     */
    protected void setRestaurantServiceFailure() {
        restaurantUpdateSuccess.set(false);
        simulatedError.set(null);
    }

    /**
     * Mock restaurant-service가 예외를 발생시키도록 설정
     */
    protected void setRestaurantServiceError(RuntimeException error) {
        simulatedError.set(error);
    }

    /**
     * ReactorRatingServiceStub 생성 (직접 테스트용)
     */
    protected ReactorRatingServiceGrpc.ReactorRatingServiceStub createReactorStub() {
        return ReactorRatingServiceGrpc.newReactorStub(grpcChannel);
    }
}
