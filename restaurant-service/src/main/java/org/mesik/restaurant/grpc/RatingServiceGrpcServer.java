package org.mesik.restaurant.grpc;

import lombok.RequiredArgsConstructor;
import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mesik.restaurant.service.RestaurantService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RatingServiceGrpcServer extends ReactorRatingServiceGrpc.RatingServiceImplBase {

    private final RestaurantService restaurantService;

    @Override
    public Mono<UpdateRatingResponse> updateRestaurantRating(Mono<UpdateRatingRequest> request) {
        return request.flatMap(req ->
                restaurantService.updateRestaurantRating(
                        req.getRestaurantId(),
                        req.getAverageRating(),
                        req.getReviewCount()
                ).map(success -> UpdateRatingResponse.newBuilder()
                        .setSuccess(success)
                        .setErrorMessage(success ? "" : "Restaurant not found")
                        .build())
                .onErrorResume(e -> Mono.just(UpdateRatingResponse.newBuilder()
                        .setSuccess(false)
                        .setErrorMessage(e.getMessage())
                        .build()))
        );
    }
}
