package org.mesik.admin.domain.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Admin Entity 테스트")
class AdminTest {

    @Nested
    @DisplayName("isLocked 메서드")
    class IsLockedTest {

        @Test
        @DisplayName("lockedUntil이 null이면 잠금 상태가 아니다")
        void should_not_be_locked_when_locked_until_is_null() {
            Admin admin = Admin.builder()
                    .lockedUntil(null)
                    .build();

            assertThat(admin.isLocked()).isFalse();
        }

        @Test
        @DisplayName("lockedUntil이 현재보다 과거이면 잠금 상태가 아니다")
        void should_not_be_locked_when_locked_until_is_past() {
            Admin admin = Admin.builder()
                    .lockedUntil(LocalDateTime.now().minusMinutes(1))
                    .build();

            assertThat(admin.isLocked()).isFalse();
        }

        @Test
        @DisplayName("lockedUntil이 현재보다 미래이면 잠금 상태이다")
        void should_be_locked_when_locked_until_is_future() {
            Admin admin = Admin.builder()
                    .lockedUntil(LocalDateTime.now().plusMinutes(30))
                    .build();

            assertThat(admin.isLocked()).isTrue();
        }
    }

    @Nested
    @DisplayName("isActive 메서드")
    class IsActiveTest {

        @Test
        @DisplayName("상태가 ACTIVE이면 활성 상태이다")
        void should_be_active_when_status_is_active() {
            Admin admin = Admin.builder()
                    .status(AdminStatus.ACTIVE)
                    .build();

            assertThat(admin.isActive()).isTrue();
        }

        @Test
        @DisplayName("상태가 SUSPENDED이면 활성 상태가 아니다")
        void should_not_be_active_when_status_is_suspended() {
            Admin admin = Admin.builder()
                    .status(AdminStatus.SUSPENDED)
                    .build();

            assertThat(admin.isActive()).isFalse();
        }

        @Test
        @DisplayName("상태가 DELETED이면 활성 상태가 아니다")
        void should_not_be_active_when_status_is_deleted() {
            Admin admin = Admin.builder()
                    .status(AdminStatus.DELETED)
                    .build();

            assertThat(admin.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("incrementLoginFailCount 메서드")
    class IncrementLoginFailCountTest {

        @Test
        @DisplayName("로그인 실패 횟수를 1 증가시킨다")
        void should_increment_login_fail_count() {
            Admin admin = Admin.builder()
                    .loginFailCount(0)
                    .build();

            Admin updated = admin.incrementLoginFailCount();

            assertThat(updated.getLoginFailCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("5회 실패 시 잠금 상태가 된다")
        void should_lock_after_five_failures() {
            Admin admin = Admin.builder()
                    .loginFailCount(4)
                    .build();

            Admin updated = admin.incrementLoginFailCount();

            assertThat(updated.getLoginFailCount()).isEqualTo(5);
            assertThat(updated.getLockedUntil()).isAfter(LocalDateTime.now());
        }
    }

    @Nested
    @DisplayName("resetLoginFailCount 메서드")
    class ResetLoginFailCountTest {

        @Test
        @DisplayName("로그인 실패 횟수를 0으로 초기화한다")
        void should_reset_login_fail_count_to_zero() {
            Admin admin = Admin.builder()
                    .loginFailCount(3)
                    .lockedUntil(LocalDateTime.now().plusMinutes(30))
                    .build();

            Admin updated = admin.resetLoginFailCount();

            assertThat(updated.getLoginFailCount()).isZero();
            assertThat(updated.getLockedUntil()).isNull();
        }
    }

    @Nested
    @DisplayName("Builder 테스트")
    class BuilderTest {

        @Test
        @DisplayName("기본값이 올바르게 설정된다")
        void should_have_correct_default_values() {
            Admin admin = Admin.builder()
                    .email("admin@test.com")
                    .password("encoded_password")
                    .name("관리자")
                    .role(AdminRole.ADMIN)
                    .build();

            assertThat(admin.getEmail()).isEqualTo("admin@test.com");
            assertThat(admin.getName()).isEqualTo("관리자");
            assertThat(admin.getRole()).isEqualTo(AdminRole.ADMIN);
        }
    }
}
