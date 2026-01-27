package org.mesik.review.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.mesik.rating.grpc.RatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Component
public class RestaurantRatingGrpcClient {

    private final RatingServiceGrpc.RatingServiceBlockingStub blockingStub;

    public RestaurantRatingGrpcClient(
            @GrpcClient("restaurant-service") RatingServiceGrpc.RatingServiceBlockingStub blockingStub) {
        this.blockingStub = blockingStub;
    }

    public Mono<Boolean> updateRestaurantRating(
            String restaurantId,
            double avgRating,
            long reviewCount,
            String triggeredBy) {

        return Mono.fromCallable(() -> {
                    UpdateRatingRequest request = UpdateRatingRequest.newBuilder()
                            .setRestaurantId(restaurantId)
                            .setAverageRating(avgRating)
                            .setReviewCount(reviewCount)
                            .setTriggeredBy(triggeredBy)
                            .build();

                    log.debug("gRPC 호출: restaurantId={}, avgRating={}, reviewCount={}, triggeredBy={}",
                            restaurantId, avgRating, reviewCount, triggeredBy);

                    UpdateRatingResponse response = blockingStub.updateRestaurantRating(request);

                    if (!response.getSuccess()) {
                        log.warn("평점 업데이트 실패: restaurantId={}, error={}",
                                restaurantId, response.getErrorMessage());
                    }

                    return response.getSuccess();
                })
                .subscribeOn(Schedulers.boundedElastic())
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: restaurantId={}, status={}", restaurantId, e.getStatus()))
                .doOnSuccess(success ->
                        log.debug("gRPC 호출 완료: restaurantId={}, success={}", restaurantId, success));
    }
}
