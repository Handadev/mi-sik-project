package org.mesik.user.cache;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("UserCacheKeys 테스트")
class UserCacheKeysTest {

    @Test
    @DisplayName("사용자 프로필 캐시 키 생성 - 정상")
    void userProfile_validUserId_returnsFormattedKey() {
        String userId = "user-123";

        String result = UserCacheKeys.userProfile(userId);

        assertThat(result).isEqualTo("user:user-123:profile");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("사용자 프로필 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void userProfile_nullOrEmpty_throwsException(String userId) {
        assertThatThrownBy(() -> UserCacheKeys.userProfile(userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User ID");
    }

    @Test
    @DisplayName("JWT 검증 결과 캐시 키 생성 - 정상")
    void jwtValidation_validUserId_returnsFormattedKey() {
        String userId = "user-123";

        String result = UserCacheKeys.jwtValidation(userId);

        assertThat(result).isEqualTo("user:user-123:jwt");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("JWT 검증 결과 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void jwtValidation_nullOrEmpty_throwsException(String userId) {
        assertThatThrownBy(() -> UserCacheKeys.jwtValidation(userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User ID");
    }

    @Test
    @DisplayName("Refresh Token 캐시 키 생성 - 정상")
    void refreshToken_validTokenHash_returnsFormattedKey() {
        String tokenHash = "abc123hash";

        String result = UserCacheKeys.refreshToken(tokenHash);

        assertThat(result).isEqualTo("user:refresh:abc123hash");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Refresh Token 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void refreshToken_nullOrEmpty_throwsException(String tokenHash) {
        assertThatThrownBy(() -> UserCacheKeys.refreshToken(tokenHash))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token hash");
    }

    @Test
    @DisplayName("TTL 키 접두사 확인")
    void ttlPrefix_returnsCorrectPrefix() {
        assertThat(UserCacheKeys.TTL_PREFIX).isEqualTo("user:");
    }

    @Test
    @DisplayName("JWT verify 캐시 키 생성 - 정상")
    void jwtVerify_validTokenHash_returnsFormattedKey() {
        String tokenHash = "abc123hash";

        String result = UserCacheKeys.jwtVerify(tokenHash);

        assertThat(result).isEqualTo("jwt:verify:abc123hash");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("JWT verify 캐시 키 생성 - null 또는 빈 문자열이면 예외")
    void jwtVerify_nullOrEmpty_throwsException(String tokenHash) {
        assertThatThrownBy(() -> UserCacheKeys.jwtVerify(tokenHash))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token hash");
    }
}
