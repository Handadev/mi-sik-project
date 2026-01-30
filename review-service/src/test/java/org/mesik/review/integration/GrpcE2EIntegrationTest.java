package org.mesik.review.integration;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mesik.review.grpc.RestaurantRatingGrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * gRPC E2E 통합 테스트.
 * <p>
 * review-service → restaurant-service gRPC 통신을 테스트합니다.
 * <p>
 * 테스트 케이스:
 * - E2E-01: 리뷰 생성 시 평점 업데이트
 * - E2E-02: 리뷰 수정 시 평점 재계산
 * - E2E-03: 리뷰 삭제 시 평점 재계산
 * - E2E-04: gRPC 서버 응답 실패 시 동작
 * - E2E-05: 일시적 오류 시 Resilience4j 동작
 */
@DisplayName("gRPC E2E 통합 테스트")
class GrpcE2EIntegrationTest extends BaseGrpcE2ETest {

    @Autowired
    private RestaurantRatingGrpcClient grpcClient;

    @BeforeEach
    void setUp() {
        // 데이터베이스 초기화
        initializeDatabase().block();

        // Mock 상태 초기화
        setRestaurantServiceSuccess();
    }

    @Test
    @DisplayName("E2E-01: 리뷰 생성 시 restaurant-service로 평점 업데이트를 전송한다")
    void shouldUpdateRestaurantRatingOnReviewCreate() {
        // given
        String restaurantId = "restaurant-e2e-001";
        double avgRating = 4.5;
        long reviewCount = 10;
        String triggeredBy = "REVIEW_CREATED";

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> {
                    assertThat(success).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("E2E-02: 리뷰 수정 시 restaurant-service로 재계산된 평점을 전송한다")
    void shouldUpdateRestaurantRatingOnReviewUpdate() {
        // given
        String restaurantId = "restaurant-e2e-002";
        double avgRating = 4.2;
        long reviewCount = 15;
        String triggeredBy = "REVIEW_UPDATED";

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> {
                    assertThat(success).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("E2E-03: 리뷰 삭제 시 restaurant-service로 재계산된 평점을 전송한다")
    void shouldUpdateRestaurantRatingOnReviewDelete() {
        // given
        String restaurantId = "restaurant-e2e-003";
        double avgRating = 3.8;
        long reviewCount = 5;
        String triggeredBy = "REVIEW_DELETED";

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> {
                    assertThat(success).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("E2E-04: restaurant-service가 실패를 반환하면 false를 받는다")
    void shouldHandleRestaurantServiceFailure() {
        // given
        String restaurantId = "non-existent-restaurant";
        double avgRating = 4.0;
        long reviewCount = 1;
        String triggeredBy = "REVIEW_CREATED";

        setRestaurantServiceFailure();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> {
                    assertThat(success).isFalse();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("E2E-05: gRPC 서버 오류 시 StatusRuntimeException이 발생한다")
    void shouldHandleGrpcServerError() {
        // given
        String restaurantId = "restaurant-e2e-005";
        double avgRating = 4.5;
        long reviewCount = 10;
        String triggeredBy = "REVIEW_CREATED";

        // gRPC UNAVAILABLE 에러 시뮬레이션
        setRestaurantServiceError(new StatusRuntimeException(Status.UNAVAILABLE));

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .expectError(StatusRuntimeException.class)
                .verify(Duration.ofSeconds(5));
    }

    @Test
    @DisplayName("직접 gRPC Stub 호출 - 성공 응답 검증")
    void shouldVerifyDirectGrpcStubCallSuccess() {
        // given
        ReactorRatingServiceGrpc.ReactorRatingServiceStub stub = createReactorStub();

        UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                .setRestaurantId("direct-test-restaurant")
                .setAverageRating(4.7)
                .setReviewCount(25)
                .setTriggeredBy("DIRECT_TEST")
                .build();

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(stub.updateRestaurantRating(Mono.just(request)))
                .assertNext(response -> {
                    assertThat(response.getSuccess()).isTrue();
                    assertThat(response.getErrorMessage()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("직접 gRPC Stub 호출 - 실패 응답 검증")
    void shouldVerifyDirectGrpcStubCallFailure() {
        // given
        ReactorRatingServiceGrpc.ReactorRatingServiceStub stub = createReactorStub();

        UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                .setRestaurantId("non-existent")
                .setAverageRating(4.0)
                .setReviewCount(1)
                .setTriggeredBy("DIRECT_TEST")
                .build();

        setRestaurantServiceFailure();

        // when & then
        StepVerifier.create(stub.updateRestaurantRating(Mono.just(request)))
                .assertNext(response -> {
                    assertThat(response.getSuccess()).isFalse();
                    assertThat(response.getErrorMessage()).isEqualTo("Restaurant not found");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("평점 범위 경계값 테스트 - 최소값 0.0")
    void shouldHandleMinimumRatingValue() {
        // given
        String restaurantId = "boundary-test-min";
        double avgRating = 0.0;
        long reviewCount = 1;
        String triggeredBy = "REVIEW_CREATED";

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> assertThat(success).isTrue())
                .verifyComplete();
    }

    @Test
    @DisplayName("평점 범위 경계값 테스트 - 최대값 5.0")
    void shouldHandleMaximumRatingValue() {
        // given
        String restaurantId = "boundary-test-max";
        double avgRating = 5.0;
        long reviewCount = 100;
        String triggeredBy = "REVIEW_CREATED";

        setRestaurantServiceSuccess();

        // when & then
        StepVerifier.create(grpcClient.updateRestaurantRating(restaurantId, avgRating, reviewCount, triggeredBy))
                .assertNext(success -> assertThat(success).isTrue())
                .verifyComplete();
    }
}
