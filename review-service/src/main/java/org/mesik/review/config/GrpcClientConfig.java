package org.mesik.review.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.mesik.rating.grpc.RatingServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Value("${grpc.client.restaurant-service.host:localhost}")
    private String restaurantServiceHost;

    @Value("${grpc.client.restaurant-service.port:9092}")
    private int restaurantServicePort;

    @Bean
    public ManagedChannel restaurantServiceChannel() {
        return ManagedChannelBuilder
                .forAddress(restaurantServiceHost, restaurantServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public RatingServiceGrpc.RatingServiceBlockingStub ratingServiceBlockingStub(
            ManagedChannel restaurantServiceChannel) {
        return RatingServiceGrpc.newBlockingStub(restaurantServiceChannel);
    }
}
