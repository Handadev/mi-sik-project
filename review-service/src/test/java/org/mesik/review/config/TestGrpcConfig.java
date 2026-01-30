package org.mesik.review.config;

import org.mesik.rating.grpc.ReactorRatingServiceGrpc;
import org.mesik.rating.grpc.UpdateRatingRequest;
import org.mesik.rating.grpc.UpdateRatingResponse;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
public class TestGrpcConfig {

    @Bean
    @Primary
    ReactorRatingServiceGrpc.ReactorRatingServiceStub testRatingServiceStub() {
        ReactorRatingServiceGrpc.ReactorRatingServiceStub mockStub = mock(ReactorRatingServiceGrpc.ReactorRatingServiceStub.class);

        when(mockStub.updateRestaurantRating(any(Mono.class)))
                .thenReturn(Mono.just(UpdateRatingResponse.newBuilder()
                        .setSuccess(true)
                        .build()));

        return mockStub;
    }
}
