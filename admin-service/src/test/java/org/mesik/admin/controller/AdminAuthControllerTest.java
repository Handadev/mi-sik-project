package org.mesik.admin.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.entity.AdminRefreshToken;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.dto.request.AdminLoginRequest;
import org.mesik.admin.dto.request.AdminSignupRequest;
import org.mesik.admin.dto.request.OtpLoginRequest;
import org.mesik.admin.dto.request.OtpVerifyRequest;
import org.mesik.admin.dto.response.AdminAuthResponse;
import org.mesik.admin.dto.response.OtpSetupResponse;
import org.mesik.admin.dto.response.TempTokenResponse;
import org.mesik.admin.config.CookieProperties;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.service.AdminAuthService;
import org.mesik.admin.service.AdminJwtService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AdminAuthController 테스트")
class AdminAuthControllerTest {

    @Mock
    private AdminAuthService adminAuthService;

    @Mock
    private AdminJwtService adminJwtService;

    @Mock
    private CookieProperties cookieProperties;

    @InjectMocks
    private AdminAuthController adminAuthController;

    @BeforeEach
    void setUp() {
        when(cookieProperties.isSecure()).thenReturn(false);
        when(cookieProperties.getSameSite()).thenReturn("Lax");
    }

    @Nested
    @DisplayName("signup 메서드")
    class SignupTest {

        @Test
        @DisplayName("회원가입에 성공한다")
        void should_signup_successfully() {
            AdminSignupRequest request = new AdminSignupRequest(
                    "admin@test.com",
                    "password123",
                    "관리자"
            );

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .name("관리자")
                    .role(AdminRole.ADMIN)
                    .status(AdminStatus.ACTIVE)
                    .build();

            when(adminAuthService.signup(any(AdminSignupRequest.class)))
                    .thenReturn(Mono.just(admin));

            StepVerifier.create(adminAuthController.signup(request))
                    .assertNext(response -> {
                        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                        assertThat(response.getBody().isSuccess()).isTrue();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("중복 이메일로 가입 시 예외가 발생한다")
        void should_throw_exception_for_duplicate_email() {
            AdminSignupRequest request = new AdminSignupRequest(
                    "admin@test.com",
                    "password123",
                    "관리자"
            );

            when(adminAuthService.signup(any(AdminSignupRequest.class)))
                    .thenReturn(Mono.error(new BusinessException(ErrorCode.DUPLICATE_EMAIL)));

            StepVerifier.create(adminAuthController.signup(request))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.DUPLICATE_EMAIL)
                    .verify();
        }
    }

    @Nested
    @DisplayName("verifyEmail 메서드")
    class VerifyEmailTest {

        @Test
        @DisplayName("이메일 인증에 성공한다")
        void should_verify_email_successfully() {
            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .emailVerified(true)
                    .build();

            when(adminAuthService.verifyEmail("valid-token"))
                    .thenReturn(Mono.just(admin));

            StepVerifier.create(adminAuthController.verifyEmail("valid-token"))
                    .assertNext(response -> {
                        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(response.getBody().isSuccess()).isTrue();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("login 메서드")
    class LoginTest {

        @Test
        @DisplayName("1차 로그인에 성공한다")
        void should_login_successfully() {
            AdminLoginRequest request = new AdminLoginRequest(
                    "admin@test.com",
                    "password123"
            );

            TempTokenResponse response = TempTokenResponse.of("temp-token", 300L);

            MockServerHttpRequest httpRequest = MockServerHttpRequest.post("/login")
                    .header("User-Agent", "Mozilla")
                    .build();

            when(adminAuthService.login(any(AdminLoginRequest.class), anyString(), anyString()))
                    .thenReturn(Mono.just(response));

            StepVerifier.create(adminAuthController.login(request, httpRequest))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().tempToken()).isEqualTo("temp-token");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("loginOtp 메서드")
    class LoginOtpTest {

        @Test
        @DisplayName("2차 로그인(OTP)에 성공한다")
        void should_login_otp_successfully() {
            OtpLoginRequest request = new OtpLoginRequest("temp-token", "123456");

            AdminRefreshToken refreshToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .build();

            AdminAuthResponse authResponse = new AdminAuthResponse(
                    "access-token",
                    refreshToken,
                    1800L
            );

            MockServerHttpRequest httpRequest = MockServerHttpRequest.post("/login/otp")
                    .header("User-Agent", "Mozilla")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(httpRequest);

            when(adminAuthService.loginOtp(any(OtpLoginRequest.class), anyString(), anyString()))
                    .thenReturn(Mono.just(authResponse));

            StepVerifier.create(adminAuthController.loginOtp(request, httpRequest, exchange))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().accessToken()).isEqualTo("access-token");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("setupOtp 메서드")
    class SetupOtpTest {

        @Test
        @DisplayName("OTP 설정 정보를 반환한다")
        void should_return_otp_setup_info() {
            OtpSetupResponse response = OtpSetupResponse.of("SECRET123", "data:image/png;base64,QR...");

            when(adminJwtService.validateToken(anyString())).thenReturn(true);
            when(adminJwtService.getAdminIdFromToken(anyString())).thenReturn(1L);
            when(adminAuthService.setupOtp(1L)).thenReturn(Mono.just(response));

            StepVerifier.create(adminAuthController.setupOtp("Bearer valid-token"))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().secret()).isEqualTo("SECRET123");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("verifyOtp 메서드")
    class VerifyOtpTest {

        @Test
        @DisplayName("OTP 검증에 성공한다")
        void should_verify_otp_successfully() {
            OtpVerifyRequest request = new OtpVerifyRequest("123456");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .otpEnabled(true)
                    .build();

            when(adminJwtService.validateToken(anyString())).thenReturn(true);
            when(adminJwtService.getAdminIdFromToken(anyString())).thenReturn(1L);
            when(adminAuthService.verifyOtp(1L, "123456")).thenReturn(Mono.just(admin));

            StepVerifier.create(adminAuthController.verifyOtp("Bearer valid-token", request))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().isSuccess()).isTrue();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("refresh 메서드")
    class RefreshTest {

        @Test
        @DisplayName("토큰 갱신에 성공한다")
        void should_refresh_tokens_successfully() {
            AdminRefreshToken refreshToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("new-refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .build();

            AdminAuthResponse authResponse = new AdminAuthResponse(
                    "new-access-token",
                    refreshToken,
                    1800L
            );

            MockServerHttpRequest httpRequest = MockServerHttpRequest.post("/refresh")
                    .cookie(new org.springframework.http.HttpCookie("refreshToken", "old-refresh-token"))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(httpRequest);

            when(adminAuthService.refreshTokens("old-refresh-token"))
                    .thenReturn(Mono.just(authResponse));

            StepVerifier.create(adminAuthController.refresh(exchange))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().accessToken()).isEqualTo("new-access-token");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("logout 메서드")
    class LogoutTest {

        @Test
        @DisplayName("로그아웃에 성공한다")
        void should_logout_successfully() {
            MockServerHttpRequest httpRequest = MockServerHttpRequest.post("/logout")
                    .cookie(new org.springframework.http.HttpCookie("refreshToken", "refresh-token"))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(httpRequest);

            when(adminAuthService.logout("refresh-token")).thenReturn(Mono.empty());

            StepVerifier.create(adminAuthController.logout(exchange))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().isSuccess()).isTrue();
                    })
                    .verifyComplete();
        }
    }
}
