package org.mesik.user.domain.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RefreshToken Entity 테스트")
class RefreshTokenTest {

    @Test
    @DisplayName("RefreshToken 엔티티를 생성할 수 있다")
    void should_create_refresh_token_entity() {
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);

        RefreshToken token = RefreshToken.builder()
                .userId(1L)
                .token("refresh-token-value")
                .expiresAt(expiresAt)
                .build();

        assertThat(token.getUserId()).isEqualTo(1L);
        assertThat(token.getToken()).isEqualTo("refresh-token-value");
        assertThat(token.getExpiresAt()).isEqualTo(expiresAt);
    }

    @Test
    @DisplayName("RefreshToken의 모든 필드가 존재해야 한다")
    void should_have_all_fields() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusDays(7);

        RefreshToken token = RefreshToken.builder()
                .id(1L)
                .userId(100L)
                .token("refresh-token-value-12345")
                .expiresAt(expiresAt)
                .createdAt(now)
                .build();

        assertThat(token.getId()).isEqualTo(1L);
        assertThat(token.getUserId()).isEqualTo(100L);
        assertThat(token.getToken()).isEqualTo("refresh-token-value-12345");
        assertThat(token.getExpiresAt()).isEqualTo(expiresAt);
        assertThat(token.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("토큰 만료 여부를 확인할 수 있다")
    void should_check_if_token_is_expired() {
        RefreshToken expiredToken = RefreshToken.builder()
                .userId(1L)
                .token("expired-token")
                .expiresAt(LocalDateTime.now().minusDays(1))
                .build();

        RefreshToken validToken = RefreshToken.builder()
                .userId(1L)
                .token("valid-token")
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();

        assertThat(expiredToken.isExpired()).isTrue();
        assertThat(validToken.isExpired()).isFalse();
    }
}
