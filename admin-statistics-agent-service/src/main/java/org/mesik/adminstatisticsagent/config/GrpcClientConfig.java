package org.mesik.adminstatisticsagent.config;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.mesik.restaurant.grpc.RestaurantServiceGrpc;
import org.mesik.review.grpc.ReviewServiceGrpc;
import org.mesik.user.grpc.UserServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub;

    @GrpcClient("restaurant-service")
    private RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantServiceBlockingStub;

    @GrpcClient("review-service")
    private ReviewServiceGrpc.ReviewServiceBlockingStub reviewServiceBlockingStub;

    @Bean
    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub() {
        return userServiceBlockingStub;
    }

    @Bean
    public RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantServiceBlockingStub() {
        return restaurantServiceBlockingStub;
    }

    @Bean
    public ReviewServiceGrpc.ReviewServiceBlockingStub reviewServiceBlockingStub() {
        return reviewServiceBlockingStub;
    }
}
