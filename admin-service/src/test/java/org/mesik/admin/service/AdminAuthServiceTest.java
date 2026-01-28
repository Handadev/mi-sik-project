package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.config.JwtProperties;
import org.mesik.admin.config.MailProperties;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.entity.AdminRefreshToken;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.domain.enums.LoginResult;
import org.mesik.admin.dto.request.AdminLoginRequest;
import org.mesik.admin.dto.request.AdminSignupRequest;
import org.mesik.admin.dto.request.OtpLoginRequest;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.repository.AdminRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminAuthService 테스트")
class AdminAuthServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AdminJwtService jwtService;

    @Mock
    private AdminRefreshTokenService refreshTokenService;

    @Mock
    private EmailService emailService;

    @Mock
    private OtpService otpService;

    @Mock
    private LoginHistoryService loginHistoryService;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private MailProperties mailProperties;

    private AdminAuthService adminAuthService;

    @BeforeEach
    void setUp() {
        adminAuthService = new AdminAuthService(
                adminRepository,
                passwordEncoder,
                jwtService,
                refreshTokenService,
                emailService,
                otpService,
                loginHistoryService,
                jwtProperties,
                mailProperties
        );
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

            when(adminRepository.existsByEmail("admin@test.com")).thenReturn(Mono.just(false));
            when(passwordEncoder.encode("password123")).thenReturn("encoded_password");
            when(mailProperties.getVerificationExpiry()).thenReturn(Duration.ofHours(24));
            when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> {
                Admin admin = invocation.getArgument(0);
                return Mono.just(Admin.builder()
                        .id(1L)
                        .email(admin.getEmail())
                        .password(admin.getPassword())
                        .name(admin.getName())
                        .role(admin.getRole())
                        .status(admin.getStatus())
                        .emailVerifyToken(admin.getEmailVerifyToken())
                        .build());
            });
            when(emailService.sendVerificationEmail(anyString(), anyString())).thenReturn(Mono.empty());

            StepVerifier.create(adminAuthService.signup(request))
                    .assertNext(admin -> {
                        assertThat(admin.getEmail()).isEqualTo("admin@test.com");
                        assertThat(admin.getName()).isEqualTo("관리자");
                        assertThat(admin.getRole()).isEqualTo(AdminRole.ADMIN);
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

            when(adminRepository.existsByEmail("admin@test.com")).thenReturn(Mono.just(true));

            StepVerifier.create(adminAuthService.signup(request))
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
                    .emailVerifyToken("valid-token")
                    .emailVerifyExpiresAt(LocalDateTime.now().plusHours(1))
                    .emailVerified(false)
                    .build();

            when(adminRepository.findByEmailVerifyToken("valid-token")).thenReturn(Mono.just(admin));
            when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            StepVerifier.create(adminAuthService.verifyEmail("valid-token"))
                    .assertNext(verifiedAdmin -> {
                        assertThat(verifiedAdmin.getEmailVerified()).isTrue();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("만료된 토큰으로 인증 시 예외가 발생한다")
        void should_throw_exception_for_expired_token() {
            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .emailVerifyToken("expired-token")
                    .emailVerifyExpiresAt(LocalDateTime.now().minusHours(1))
                    .emailVerified(false)
                    .build();

            when(adminRepository.findByEmailVerifyToken("expired-token")).thenReturn(Mono.just(admin));

            StepVerifier.create(adminAuthService.verifyEmail("expired-token"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.EMAIL_VERIFICATION_EXPIRED)
                    .verify();
        }
    }

    @Nested
    @DisplayName("login 메서드 (1차 로그인)")
    class LoginTest {

        @Test
        @DisplayName("1차 로그인에 성공하여 TempToken을 반환한다")
        void should_login_and_return_temp_token() {
            AdminLoginRequest request = new AdminLoginRequest("admin@test.com", "password123");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .password("encoded_password")
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(true)
                    .otpEnabled(true)
                    .loginFailCount(0)
                    .build();

            when(adminRepository.findByEmail("admin@test.com")).thenReturn(Mono.just(admin));
            when(passwordEncoder.matches("password123", "encoded_password")).thenReturn(true);
            when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
            when(jwtService.generateTempToken(any(Admin.class))).thenReturn("temp-token");
            when(jwtProperties.getTempTokenExpirySeconds()).thenReturn(300L);
            when(loginHistoryService.recordLogin(anyLong(), any(LoginResult.class), anyString(), anyString()))
                    .thenReturn(Mono.empty());

            StepVerifier.create(adminAuthService.login(request, "127.0.0.1", "Mozilla"))
                    .assertNext(response -> {
                        assertThat(response.status()).isEqualTo("OTP_REQUIRED");
                        assertThat(response.tempToken()).isEqualTo("temp-token");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("잘못된 비밀번호로 로그인 시 예외가 발생하고 실패 횟수가 증가한다")
        void should_throw_exception_for_wrong_password() {
            AdminLoginRequest request = new AdminLoginRequest("admin@test.com", "wrong_password");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .password("encoded_password")
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(true)
                    .loginFailCount(0)
                    .build();

            when(adminRepository.findByEmail("admin@test.com")).thenReturn(Mono.just(admin));
            when(passwordEncoder.matches("wrong_password", "encoded_password")).thenReturn(false);
            when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
            when(loginHistoryService.recordLogin(anyLong(), any(LoginResult.class), anyString(), anyString()))
                    .thenReturn(Mono.empty());

            StepVerifier.create(adminAuthService.login(request, "127.0.0.1", "Mozilla"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_CREDENTIALS)
                    .verify();
        }

        @Test
        @DisplayName("잠긴 계정으로 로그인 시 예외가 발생한다")
        void should_throw_exception_for_locked_account() {
            AdminLoginRequest request = new AdminLoginRequest("admin@test.com", "password123");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .password("encoded_password")
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(true)
                    .loginFailCount(5)
                    .lockedUntil(LocalDateTime.now().plusMinutes(30))
                    .build();

            when(adminRepository.findByEmail("admin@test.com")).thenReturn(Mono.just(admin));

            StepVerifier.create(adminAuthService.login(request, "127.0.0.1", "Mozilla"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.ADMIN_LOCKED)
                    .verify();
        }
    }

    @Nested
    @DisplayName("loginOtp 메서드 (2차 로그인)")
    class LoginOtpTest {

        @Test
        @DisplayName("OTP 검증에 성공하여 JWT를 발급한다")
        void should_verify_otp_and_issue_jwt() {
            OtpLoginRequest request = new OtpLoginRequest("temp-token", "123456");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .otpSecret("secret")
                    .otpEnabled(true)
                    .status(AdminStatus.ACTIVE)
                    .build();

            AdminRefreshToken refreshToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("refresh-token")
                    .build();

            when(jwtService.validateToken("temp-token")).thenReturn(true);
            when(jwtService.isTempToken("temp-token")).thenReturn(true);
            when(jwtService.getAdminIdFromToken("temp-token")).thenReturn(1L);
            when(adminRepository.findById(1L)).thenReturn(Mono.just(admin));
            when(otpService.verifyCode("secret", "123456")).thenReturn(true);
            when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
            when(jwtService.generateAccessToken(any(Admin.class))).thenReturn("access-token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(1800L);
            when(refreshTokenService.createRefreshToken(any(Admin.class))).thenReturn(Mono.just(refreshToken));
            when(loginHistoryService.recordLogin(anyLong(), any(LoginResult.class), anyString(), anyString()))
                    .thenReturn(Mono.empty());

            StepVerifier.create(adminAuthService.loginOtp(request, "127.0.0.1", "Mozilla"))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("access-token");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("잘못된 OTP 코드 시 예외가 발생한다")
        void should_throw_exception_for_invalid_otp() {
            OtpLoginRequest request = new OtpLoginRequest("temp-token", "000000");

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .otpSecret("secret")
                    .otpEnabled(true)
                    .status(AdminStatus.ACTIVE)
                    .build();

            when(jwtService.validateToken("temp-token")).thenReturn(true);
            when(jwtService.isTempToken("temp-token")).thenReturn(true);
            when(jwtService.getAdminIdFromToken("temp-token")).thenReturn(1L);
            when(adminRepository.findById(1L)).thenReturn(Mono.just(admin));
            when(otpService.verifyCode("secret", "000000")).thenReturn(false);
            when(loginHistoryService.recordLogin(anyLong(), any(LoginResult.class), anyString(), anyString()))
                    .thenReturn(Mono.empty());

            StepVerifier.create(adminAuthService.loginOtp(request, "127.0.0.1", "Mozilla"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_OTP_CODE)
                    .verify();
        }
    }

    @Nested
    @DisplayName("refreshTokens 메서드")
    class RefreshTokensTest {

        @Test
        @DisplayName("토큰 갱신에 성공한다")
        void should_refresh_tokens_successfully() {
            AdminRefreshToken refreshToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("new-refresh-token")
                    .build();

            Admin admin = Admin.builder()
                    .id(1L)
                    .email("admin@test.com")
                    .status(AdminStatus.ACTIVE)
                    .role(AdminRole.ADMIN)
                    .build();

            when(refreshTokenService.rotateRefreshToken("old-refresh-token")).thenReturn(Mono.just(refreshToken));
            when(adminRepository.findById(1L)).thenReturn(Mono.just(admin));
            when(jwtService.generateAccessToken(any(Admin.class))).thenReturn("new-access-token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(1800L);

            StepVerifier.create(adminAuthService.refreshTokens("old-refresh-token"))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("new-access-token");
                        assertThat(response.refreshToken().getToken()).isEqualTo("new-refresh-token");
                    })
                    .verifyComplete();
        }
    }
}
