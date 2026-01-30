package org.mesik.restaurant.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.mesik.rating.grpc.RatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.mesik.restaurant.service.RestaurantService;

@GrpcService
@RequiredArgsConstructor
public class RatingServiceGrpcServer extends RatingServiceGrpc.RatingServiceImplBase {

    private final RestaurantService restaurantService;

    @Override
    public void updateRestaurantRating(UpdateRatingRequest request,
                                       StreamObserver<UpdateRatingResponse> responseObserver) {
        restaurantService.updateRestaurantRating(
                request.getRestaurantId(),
                request.getAverageRating(),
                request.getReviewCount()
        ).subscribe(
                success -> {
                    responseObserver.onNext(UpdateRatingResponse.newBuilder()
                            .setSuccess(success)
                            .setErrorMessage(success ? "" : "Restaurant not found")
                            .build());
                    responseObserver.onCompleted();
                },
                error -> {
                    responseObserver.onNext(UpdateRatingResponse.newBuilder()
                            .setSuccess(false)
                            .setErrorMessage(error.getMessage())
                            .build());
                    responseObserver.onCompleted();
                }
        );
    }
}
