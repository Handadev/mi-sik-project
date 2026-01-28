package org.mesik.adminstatisticsagent.config;

import com.anthropic.client.AnthropicClient;
import org.mesik.restaurant.grpc.RestaurantServiceGrpc;
import org.mesik.review.grpc.ReviewServiceGrpc;
import org.mesik.user.grpc.UserServiceGrpc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.mockito.Mockito.mock;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary
    public AnthropicClient anthropicClient() {
        return mock(AnthropicClient.class);
    }

    @Bean
    @Primary
    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub() {
        return mock(UserServiceGrpc.UserServiceBlockingStub.class);
    }

    @Bean
    @Primary
    public RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantServiceBlockingStub() {
        return mock(RestaurantServiceGrpc.RestaurantServiceBlockingStub.class);
    }

    @Bean
    @Primary
    public ReviewServiceGrpc.ReviewServiceBlockingStub reviewServiceBlockingStub() {
        return mock(ReviewServiceGrpc.ReviewServiceBlockingStub.class);
    }
}
