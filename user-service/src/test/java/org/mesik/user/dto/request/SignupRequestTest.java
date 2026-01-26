package org.mesik.user.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SignupRequest DTO 테스트")
class SignupRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("유효한 회원가입 요청은 검증을 통과한다")
    void should_pass_validation_with_valid_request() {
        SignupRequest request = new SignupRequest(
                "test@example.com",
                "Password1!",
                "테스트유저"
        );

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"invalid-email", "test@", "@example.com"})
    @DisplayName("잘못된 이메일 형식은 검증에 실패한다")
    void should_fail_validation_with_invalid_email(String email) {
        SignupRequest request = new SignupRequest(
                email,
                "Password1!",
                "테스트유저"
        );

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"short", "nouppercase1!", "NOLOWERCASE1!", "NoNumber!", "NoSpecial1"})
    @DisplayName("잘못된 비밀번호 형식은 검증에 실패한다")
    void should_fail_validation_with_invalid_password(String password) {
        SignupRequest request = new SignupRequest(
                "test@example.com",
                password,
                "테스트유저"
        );

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("닉네임은 필수 값이다")
    void should_fail_validation_with_empty_nickname(String nickname) {
        SignupRequest request = new SignupRequest(
                "test@example.com",
                "Password1!",
                nickname
        );

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }
}
