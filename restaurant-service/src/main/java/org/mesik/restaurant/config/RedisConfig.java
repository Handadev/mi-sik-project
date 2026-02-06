package org.mesik.restaurant.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.mesik.restaurant.cache.H3MarkerCache;
import org.mesik.restaurant.cache.H3ViewportCache;
import org.mesik.restaurant.cache.PopularRestaurantCache;
import org.mesik.restaurant.cache.RegionalRestaurantCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 설정.
 * 레스토랑 상세, H3 지역, 인기 목록 캐시에 사용되는 ReactiveRedisTemplate을 구성합니다.
 */
@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {

        RedisSerializationContext<String, String> serializationContext =
                RedisSerializationContext.<String, String>newSerializationContext()
                        .key(StringRedisSerializer.UTF_8)
                        .value(StringRedisSerializer.UTF_8)
                        .hashKey(StringRedisSerializer.UTF_8)
                        .hashValue(StringRedisSerializer.UTF_8)
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }

    @Bean
    public ReactiveRedisTemplate<String, RegionalRestaurantCache> regionalCacheRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        return createJsonRedisTemplate(connectionFactory, RegionalRestaurantCache.class);
    }

    @Bean
    public ReactiveRedisTemplate<String, PopularRestaurantCache> popularCacheRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        return createJsonRedisTemplate(connectionFactory, PopularRestaurantCache.class);
    }

    @Bean
    public ReactiveRedisTemplate<String, H3MarkerCache> markerCacheRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        return createJsonRedisTemplate(connectionFactory, H3MarkerCache.class);
    }

    @Bean
    public ReactiveRedisTemplate<String, H3ViewportCache> viewportCacheRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        return createJsonRedisTemplate(connectionFactory, H3ViewportCache.class);
    }

    private <T> ReactiveRedisTemplate<String, T> createJsonRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory,
            Class<T> valueType) {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Jackson2JsonRedisSerializer<T> jsonSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, valueType);

        RedisSerializationContext<String, T> serializationContext =
                RedisSerializationContext.<String, T>newSerializationContext()
                        .key(StringRedisSerializer.UTF_8)
                        .value(jsonSerializer)
                        .hashKey(StringRedisSerializer.UTF_8)
                        .hashValue(jsonSerializer)
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
}
