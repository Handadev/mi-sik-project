package org.mesik.restaurant.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DisplayName("RedisConfig 테스트")
class RedisConfigTest {

    private final RedisConfig redisConfig = new RedisConfig();

    @Test
    @DisplayName("ReactiveRedisTemplate 빈 생성")
    void reactiveRedisTemplate_createsBean() {
        ReactiveRedisConnectionFactory connectionFactory = mock(ReactiveRedisConnectionFactory.class);

        ReactiveRedisTemplate<String, String> template = redisConfig.reactiveRedisTemplate(connectionFactory);

        assertThat(template).isNotNull();
    }

    @Test
    @DisplayName("CacheProperties 빈 생성 및 기본값 확인")
    void cacheProperties_hasDefaultValues() {
        CacheProperties properties = new CacheProperties();

        assertThat(properties.getTtl()).isNotNull();
        assertThat(properties.getTtl().getHot()).isNotNull();
        assertThat(properties.getTtl().getWarm()).isNotNull();
        assertThat(properties.getTtl().getCold()).isNotNull();
    }
}
