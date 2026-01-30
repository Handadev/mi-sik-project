package org.mesik.review.grpc;

import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

    @Bean
    ReactorRatingServiceGrpc.ReactorRatingServiceStub ratingServiceStub(GrpcChannelFactory channelFactory) {
        return ReactorRatingServiceGrpc.newReactorStub(
                channelFactory.createChannel("restaurant-service")
        );
    }
}
