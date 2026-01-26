package org.mesik.user.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("R2DBC Enum Converter 테스트")
class R2dbcEnumConverterTest {

    private final AuthProviderReadConverter authProviderReadConverter = new AuthProviderReadConverter();
    private final AuthProviderWriteConverter authProviderWriteConverter = new AuthProviderWriteConverter();
    private final UserStatusReadConverter userStatusReadConverter = new UserStatusReadConverter();
    private final UserStatusWriteConverter userStatusWriteConverter = new UserStatusWriteConverter();

    @Test
    @DisplayName("AuthProvider를 String으로 변환할 수 있다")
    void should_convert_auth_provider_to_string() {
        assertThat(authProviderWriteConverter.convert(AuthProvider.LOCAL)).isEqualTo("LOCAL");
        assertThat(authProviderWriteConverter.convert(AuthProvider.GOOGLE)).isEqualTo("GOOGLE");
        assertThat(authProviderWriteConverter.convert(AuthProvider.LOCAL_GOOGLE)).isEqualTo("LOCAL_GOOGLE");
    }

    @Test
    @DisplayName("String을 AuthProvider로 변환할 수 있다")
    void should_convert_string_to_auth_provider() {
        assertThat(authProviderReadConverter.convert("LOCAL")).isEqualTo(AuthProvider.LOCAL);
        assertThat(authProviderReadConverter.convert("GOOGLE")).isEqualTo(AuthProvider.GOOGLE);
        assertThat(authProviderReadConverter.convert("LOCAL_GOOGLE")).isEqualTo(AuthProvider.LOCAL_GOOGLE);
    }

    @Test
    @DisplayName("UserStatus를 String으로 변환할 수 있다")
    void should_convert_user_status_to_string() {
        assertThat(userStatusWriteConverter.convert(UserStatus.ACTIVE)).isEqualTo("ACTIVE");
        assertThat(userStatusWriteConverter.convert(UserStatus.SUSPENDED)).isEqualTo("SUSPENDED");
        assertThat(userStatusWriteConverter.convert(UserStatus.DELETED)).isEqualTo("DELETED");
    }

    @Test
    @DisplayName("String을 UserStatus로 변환할 수 있다")
    void should_convert_string_to_user_status() {
        assertThat(userStatusReadConverter.convert("ACTIVE")).isEqualTo(UserStatus.ACTIVE);
        assertThat(userStatusReadConverter.convert("SUSPENDED")).isEqualTo(UserStatus.SUSPENDED);
        assertThat(userStatusReadConverter.convert("DELETED")).isEqualTo(UserStatus.DELETED);
    }
}
