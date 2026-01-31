package org.mesik.review.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.mesik.review.cache.RestaurantRatingCache;
import org.mesik.review.cache.ReviewListCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    private ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return objectMapper;
    }

    @SuppressWarnings("removal")
    @Bean
    public ReactiveRedisTemplate<String, RestaurantRatingCache> restaurantRatingRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {

        Jackson2JsonRedisSerializer<RestaurantRatingCache> valueSerializer =
                new Jackson2JsonRedisSerializer<>(createObjectMapper(), RestaurantRatingCache.class);

        RedisSerializationContext<String, RestaurantRatingCache> serializationContext =
                RedisSerializationContext.<String, RestaurantRatingCache>newSerializationContext()
                        .key(StringRedisSerializer.UTF_8)
                        .value(valueSerializer)
                        .hashKey(StringRedisSerializer.UTF_8)
                        .hashValue(valueSerializer)
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }

    @SuppressWarnings("removal")
    @Bean
    public ReactiveRedisTemplate<String, ReviewListCache> reviewListRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {

        Jackson2JsonRedisSerializer<ReviewListCache> valueSerializer =
                new Jackson2JsonRedisSerializer<>(createObjectMapper(), ReviewListCache.class);

        RedisSerializationContext<String, ReviewListCache> serializationContext =
                RedisSerializationContext.<String, ReviewListCache>newSerializationContext()
                        .key(StringRedisSerializer.UTF_8)
                        .value(valueSerializer)
                        .hashKey(StringRedisSerializer.UTF_8)
                        .hashValue(valueSerializer)
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
}
