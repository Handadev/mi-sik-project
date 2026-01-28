package org.mesik.admin.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LoginResult Enum 테스트")
class LoginResultTest {

    @Test
    @DisplayName("SUCCESS 결과가 존재한다")
    void should_have_success_result() {
        assertThat(LoginResult.SUCCESS).isNotNull();
        assertThat(LoginResult.SUCCESS.getDescription()).isEqualTo("로그인 성공");
    }

    @Test
    @DisplayName("FAIL_PASSWORD 결과가 존재한다")
    void should_have_fail_password_result() {
        assertThat(LoginResult.FAIL_PASSWORD).isNotNull();
        assertThat(LoginResult.FAIL_PASSWORD.getDescription()).isEqualTo("비밀번호 실패");
    }

    @Test
    @DisplayName("FAIL_OTP 결과가 존재한다")
    void should_have_fail_otp_result() {
        assertThat(LoginResult.FAIL_OTP).isNotNull();
        assertThat(LoginResult.FAIL_OTP.getDescription()).isEqualTo("OTP 실패");
    }

    @Test
    @DisplayName("LOCKED 결과가 존재한다")
    void should_have_locked_result() {
        assertThat(LoginResult.LOCKED).isNotNull();
        assertThat(LoginResult.LOCKED.getDescription()).isEqualTo("계정 잠금");
    }

    @Test
    @DisplayName("결과 총 4개가 존재한다")
    void should_have_four_results() {
        assertThat(LoginResult.values()).hasSize(4);
    }
}
