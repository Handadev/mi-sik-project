package org.mesik.user.domain.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("User Entity 테스트")
class UserTest {

    @Test
    @DisplayName("User 엔티티를 생성할 수 있다")
    void should_create_user_entity() {
        User user = User.builder()
                .email("test@example.com")
                .password("encodedPassword")
                .nickname("테스트유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .build();

        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPassword()).isEqualTo("encodedPassword");
        assertThat(user.getNickname()).isEqualTo("테스트유저");
        assertThat(user.getProvider()).isEqualTo(AuthProvider.LOCAL);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    @DisplayName("Google OAuth 사용자를 생성할 수 있다")
    void should_create_google_oauth_user() {
        User user = User.builder()
                .email("google@example.com")
                .nickname("구글유저")
                .provider(AuthProvider.GOOGLE)
                .providerId("google-sub-12345")
                .profileImageUrl("https://example.com/profile.jpg")
                .status(UserStatus.ACTIVE)
                .build();

        assertThat(user.getProvider()).isEqualTo(AuthProvider.GOOGLE);
        assertThat(user.getProviderId()).isEqualTo("google-sub-12345");
        assertThat(user.getProfileImageUrl()).isEqualTo("https://example.com/profile.jpg");
        assertThat(user.getPassword()).isNull();
    }

    @Test
    @DisplayName("User의 모든 필드가 존재해야 한다")
    void should_have_all_fields() {
        LocalDateTime now = LocalDateTime.now();

        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .nickname("테스트유저")
                .profileImageUrl("https://example.com/profile.jpg")
                .provider(AuthProvider.LOCAL_GOOGLE)
                .providerId("google-sub-12345")
                .status(UserStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPassword()).isEqualTo("encodedPassword");
        assertThat(user.getNickname()).isEqualTo("테스트유저");
        assertThat(user.getProfileImageUrl()).isEqualTo("https://example.com/profile.jpg");
        assertThat(user.getProvider()).isEqualTo(AuthProvider.LOCAL_GOOGLE);
        assertThat(user.getProviderId()).isEqualTo("google-sub-12345");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getCreatedAt()).isEqualTo(now);
        assertThat(user.getUpdatedAt()).isEqualTo(now);
    }
}
