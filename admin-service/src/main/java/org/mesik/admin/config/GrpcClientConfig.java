package org.mesik.admin.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.mesik.restaurant.grpc.RestaurantServiceGrpc;
import org.mesik.review.grpc.ReviewServiceGrpc;
import org.mesik.user.grpc.UserServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Value("${grpc.client.user-service.host:localhost}")
    private String userServiceHost;

    @Value("${grpc.client.user-service.port:9091}")
    private int userServicePort;

    @Value("${grpc.client.restaurant-service.host:localhost}")
    private String restaurantServiceHost;

    @Value("${grpc.client.restaurant-service.port:9092}")
    private int restaurantServicePort;

    @Value("${grpc.client.review-service.host:localhost}")
    private String reviewServiceHost;

    @Value("${grpc.client.review-service.port:9093}")
    private int reviewServicePort;

    @Bean
    public ManagedChannel userServiceChannel() {
        return ManagedChannelBuilder
                .forAddress(userServiceHost, userServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public ManagedChannel restaurantServiceChannel() {
        return ManagedChannelBuilder
                .forAddress(restaurantServiceHost, restaurantServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public ManagedChannel reviewServiceChannel() {
        return ManagedChannelBuilder
                .forAddress(reviewServiceHost, reviewServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub(
            ManagedChannel userServiceChannel) {
        return UserServiceGrpc.newBlockingStub(userServiceChannel);
    }

    @Bean
    public RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantServiceBlockingStub(
            ManagedChannel restaurantServiceChannel) {
        return RestaurantServiceGrpc.newBlockingStub(restaurantServiceChannel);
    }

    @Bean
    public ReviewServiceGrpc.ReviewServiceBlockingStub reviewServiceBlockingStub(
            ManagedChannel reviewServiceChannel) {
        return ReviewServiceGrpc.newBlockingStub(reviewServiceChannel);
    }
}
