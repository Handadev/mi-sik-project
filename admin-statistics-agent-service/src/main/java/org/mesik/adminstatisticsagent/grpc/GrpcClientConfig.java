package org.mesik.adminstatisticsagent.grpc;

import org.mesik.restaurant.grpc.ReactorRestaurantServiceGrpc;
import org.mesik.review.grpc.ReactorReviewServiceGrpc;
import org.mesik.user.grpc.ReactorUserServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

    @Bean
    ReactorUserServiceGrpc.ReactorUserServiceStub userServiceStub(GrpcChannelFactory channelFactory) {
        return ReactorUserServiceGrpc.newReactorStub(
                channelFactory.createChannel("user-service")
        );
    }

    @Bean
    ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub restaurantServiceStub(GrpcChannelFactory channelFactory) {
        return ReactorRestaurantServiceGrpc.newReactorStub(
                channelFactory.createChannel("restaurant-service")
        );
    }

    @Bean
    ReactorReviewServiceGrpc.ReactorReviewServiceStub reviewServiceStub(GrpcChannelFactory channelFactory) {
        return ReactorReviewServiceGrpc.newReactorStub(
                channelFactory.createChannel("review-service")
        );
    }
}
