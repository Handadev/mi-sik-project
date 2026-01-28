package org.mesik.admin.domain.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AdminRefreshToken Entity 테스트")
class AdminRefreshTokenTest {

    @Nested
    @DisplayName("isExpired 메서드")
    class IsExpiredTest {

        @Test
        @DisplayName("만료 시간이 현재보다 과거이면 만료된 상태이다")
        void should_be_expired_when_expires_at_is_past() {
            AdminRefreshToken token = AdminRefreshToken.builder()
                    .expiresAt(LocalDateTime.now().minusMinutes(1))
                    .build();

            assertThat(token.isExpired()).isTrue();
        }

        @Test
        @DisplayName("만료 시간이 현재보다 미래이면 만료되지 않은 상태이다")
        void should_not_be_expired_when_expires_at_is_future() {
            AdminRefreshToken token = AdminRefreshToken.builder()
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .build();

            assertThat(token.isExpired()).isFalse();
        }
    }

    @Nested
    @DisplayName("isInactive 메서드")
    class IsInactiveTest {

        @Test
        @DisplayName("마지막 활동 시간이 30분 전보다 과거이면 비활성 상태이다")
        void should_be_inactive_when_last_activity_is_over_30_minutes() {
            AdminRefreshToken token = AdminRefreshToken.builder()
                    .lastActivityAt(LocalDateTime.now().minusMinutes(31))
                    .build();

            assertThat(token.isInactive(30)).isTrue();
        }

        @Test
        @DisplayName("마지막 활동 시간이 30분 이내이면 활성 상태이다")
        void should_be_active_when_last_activity_is_within_30_minutes() {
            AdminRefreshToken token = AdminRefreshToken.builder()
                    .lastActivityAt(LocalDateTime.now().minusMinutes(29))
                    .build();

            assertThat(token.isInactive(30)).isFalse();
        }
    }

    @Nested
    @DisplayName("updateLastActivity 메서드")
    class UpdateLastActivityTest {

        @Test
        @DisplayName("마지막 활동 시간을 현재 시간으로 업데이트한다")
        void should_update_last_activity_to_now() {
            LocalDateTime oldTime = LocalDateTime.now().minusMinutes(10);
            AdminRefreshToken token = AdminRefreshToken.builder()
                    .lastActivityAt(oldTime)
                    .build();

            AdminRefreshToken updated = token.updateLastActivity();

            assertThat(updated.getLastActivityAt()).isAfter(oldTime);
        }
    }
}
