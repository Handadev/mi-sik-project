package org.mesik.admin.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.time.SystemTimeProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.dto.request.AdminLoginRequest;
import org.mesik.admin.dto.request.AdminSignupRequest;
import org.mesik.admin.dto.request.OtpLoginRequest;
import org.mesik.admin.dto.request.OtpVerifyRequest;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.OtpSetupResponse;
import org.mesik.admin.dto.response.TempTokenResponse;
import org.mesik.admin.dto.response.AdminTokenResponse;
import org.mesik.admin.repository.AdminRepository;
import org.mesik.admin.service.EmailService;
import org.mesik.admin.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import reactor.core.publisher.Mono;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 관리자 인증 통합 테스트
 * Testcontainers MariaDB를 사용하여 실제 데이터베이스 환경에서 테스트
 */
@DisplayName("관리자 인증 통합 테스트")
class AdminAuthIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @MockitoBean
    private EmailService emailService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String AUTH_BASE_URL = "/api/v1/admin/auth";

    @Nested
    @DisplayName("회원가입 API")
    class SignupTest {

        @Test
        @DisplayName("회원가입에 성공한다")
        void signup_success() {
            // given
            when(emailService.sendVerificationEmail(anyString(), anyString()))
                    .thenReturn(Mono.empty());

            AdminSignupRequest request = new AdminSignupRequest(
                    "admin@test.com",
                    "password123",
                    "테스트관리자"
            );

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("회원가입이 완료되었습니다. 이메일을 확인해주세요.");
        }

        @Test
        @DisplayName("중복 이메일로 회원가입 시 실패한다")
        void signup_duplicateEmail_fails() {
            // given: 기존 관리자 생성
            createAdmin("admin@test.com", "기존관리자");

            // when & then
            AdminSignupRequest request = new AdminSignupRequest(
                    "admin@test.com",
                    "password123",
                    "새관리자"
            );

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("잘못된 이메일 형식으로 회원가입 시 실패한다")
        void signup_invalidEmail_fails() {
            AdminSignupRequest request = new AdminSignupRequest(
                    "invalid-email",
                    "password123",
                    "테스트관리자"
            );

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("이메일 인증 API")
    class VerifyEmailTest {

        @Test
        @DisplayName("유효한 토큰으로 이메일 인증에 성공한다")
        void verifyEmail_success() {
            // given
            String verifyToken = "valid-verify-token";
            Admin admin = Admin.builder()
                    .email("admin@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("테스트관리자")
                    .role(AdminRole.ADMIN)
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(false)
                    .emailVerifyToken(verifyToken)
                    .emailVerifyExpiresAt(LocalDateTime.now().plusHours(24))
                    .otpEnabled(false)
                    .loginFailCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            adminRepository.save(admin).block();

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/verify-email?token=" + verifyToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("이메일 인증이 완료되었습니다.");
        }

        @Test
        @DisplayName("만료된 토큰으로 이메일 인증 시 실패한다")
        void verifyEmail_expiredToken_fails() {
            // given
            String verifyToken = "expired-verify-token";
            Admin admin = Admin.builder()
                    .email("admin@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("테스트관리자")
                    .role(AdminRole.ADMIN)
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(false)
                    .emailVerifyToken(verifyToken)
                    .emailVerifyExpiresAt(LocalDateTime.now().minusHours(1))
                    .otpEnabled(false)
                    .loginFailCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            adminRepository.save(admin).block();

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/verify-email?token=" + verifyToken)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("OTP 설정 API")
    class OtpSetupTest {

        @Test
        @DisplayName("OTP 설정 정보를 반환한다")
        void setupOtp_success() {
            // given
            Admin admin = createVerifiedAdmin("admin@test.com", "테스트관리자");
            String tempToken = generateTempToken(admin);

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/otp/setup")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.secret").isNotEmpty()
                    .jsonPath("$.data.qrCodeBase64").isNotEmpty();
        }
    }

    @Nested
    @DisplayName("OTP 검증 API")
    class OtpVerifyTest {

        @Test
        @DisplayName("유효한 OTP 코드로 검증에 성공한다")
        void verifyOtp_success() {
            // given
            String secret = otpService.generateSecret();
            Admin admin = createAdminWithOtpSecret("admin@test.com", "테스트관리자", secret);
            String tempToken = generateTempToken(admin);

            // OTP 코드 생성
            String otpCode = generateOtpCode(secret);

            OtpVerifyRequest request = new OtpVerifyRequest(otpCode);

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/otp/verify")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true);
        }
    }

    @Nested
    @DisplayName("1차 로그인 API")
    class LoginTest {

        @Test
        @DisplayName("1차 로그인(이메일+비밀번호)에 성공하면 tempToken을 반환한다")
        void login_success() {
            // given
            String password = "password123";
            Admin admin = createFullySetupAdmin("admin@test.com", "테스트관리자", password);

            AdminLoginRequest request = new AdminLoginRequest(
                    "admin@test.com",
                    password
            );

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.status").isEqualTo("OTP_REQUIRED")
                    .jsonPath("$.data.tempToken").isNotEmpty()
                    .jsonPath("$.data.expiresIn").isNumber();
        }

        @Test
        @DisplayName("잘못된 비밀번호로 로그인 시 실패한다")
        void login_wrongPassword_fails() {
            // given
            createFullySetupAdmin("admin@test.com", "테스트관리자", "password123");

            AdminLoginRequest request = new AdminLoginRequest(
                    "admin@test.com",
                    "wrongpassword"
            );

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("이메일 미인증 상태에서 로그인 시 실패한다")
        void login_emailNotVerified_fails() {
            // given
            Admin admin = Admin.builder()
                    .email("admin@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("테스트관리자")
                    .role(AdminRole.ADMIN)
                    .status(AdminStatus.ACTIVE)
                    .emailVerified(false)
                    .otpEnabled(true)
                    .otpSecret(otpService.generateSecret())
                    .loginFailCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            adminRepository.save(admin).block();

            AdminLoginRequest request = new AdminLoginRequest(
                    "admin@test.com",
                    "password123"
            );

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("2차 로그인 (OTP) API")
    class LoginOtpTest {

        @Test
        @DisplayName("유효한 OTP 코드로 2차 로그인에 성공하면 JWT를 반환한다")
        void loginOtp_success() {
            // given
            String password = "password123";
            String secret = otpService.generateSecret();
            Admin admin = createFullySetupAdminWithSecret("admin@test.com", "테스트관리자", password, secret);

            // 1차 로그인으로 tempToken 획득
            AdminLoginRequest loginRequest = new AdminLoginRequest("admin@test.com", password);

            String tempToken = webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(loginRequest)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .returnResult()
                    .getResponseBody();

            // tempToken 추출
            String extractedTempToken = extractTempToken(tempToken);

            // OTP 코드 생성
            String otpCode = generateOtpCode(secret);

            OtpLoginRequest otpRequest = new OtpLoginRequest(extractedTempToken, otpCode);

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login/otp")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(otpRequest)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.accessToken").isNotEmpty()
                    .jsonPath("$.data.expiresIn").isNumber();
        }

        @Test
        @DisplayName("잘못된 OTP 코드로 2차 로그인 시 실패한다")
        void loginOtp_invalidOtp_fails() {
            // given
            String password = "password123";
            Admin admin = createFullySetupAdmin("admin@test.com", "테스트관리자", password);

            // 1차 로그인으로 tempToken 획득
            AdminLoginRequest loginRequest = new AdminLoginRequest("admin@test.com", password);

            String tempToken = webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(loginRequest)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .returnResult()
                    .getResponseBody();

            String extractedTempToken = extractTempToken(tempToken);

            OtpLoginRequest otpRequest = new OtpLoginRequest(extractedTempToken, "000000");

            // when & then
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login/otp")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(otpRequest)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("토큰 갱신 API")
    class RefreshTest {

        @Test
        @DisplayName("refreshToken 쿠키 없이 토큰 갱신 시 실패한다")
        void refresh_noCookie_fails() {
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/refresh")
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("로그아웃 API")
    class LogoutTest {

        @Test
        @DisplayName("로그아웃에 성공한다")
        void logout_success() {
            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/logout")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true);
        }
    }

    @Nested
    @DisplayName("전체 인증 플로우 통합 테스트")
    class FullAuthFlowTest {

        @Test
        @DisplayName("회원가입 → 이메일 인증 → OTP 설정 → 로그인 전체 플로우가 성공한다")
        void fullAuthFlow_success() throws Exception {
            // given
            when(emailService.sendVerificationEmail(anyString(), anyString()))
                    .thenReturn(Mono.empty());

            String email = "newadmin@test.com";
            String password = "password123";
            String name = "신규관리자";

            // 1. 회원가입
            AdminSignupRequest signupRequest = new AdminSignupRequest(email, password, name);

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(signupRequest)
                    .exchange()
                    .expectStatus().isCreated();

            // 2. 이메일 인증 (직접 DB에서 토큰 조회 후 인증)
            Admin savedAdmin = adminRepository.findByEmail(email).block();
            assertThat(savedAdmin).isNotNull();
            String emailVerifyToken = savedAdmin.getEmailVerifyToken();

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/verify-email?token=" + emailVerifyToken)
                    .exchange()
                    .expectStatus().isOk();

            // 3. OTP 설정을 위한 임시 토큰 생성 (이메일 인증 후 관리자 조회)
            Admin verifiedAdmin = adminRepository.findByEmail(email).block();
            String tempTokenForOtp = generateTempToken(verifiedAdmin);

            // 4. OTP 설정
            String otpSetupResponse = webTestClient.post()
                    .uri(AUTH_BASE_URL + "/otp/setup")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempTokenForOtp)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .returnResult()
                    .getResponseBody();

            String secret = extractOtpSecret(otpSetupResponse);

            // 5. OTP 검증
            String otpCode = generateOtpCode(secret);
            OtpVerifyRequest verifyRequest = new OtpVerifyRequest(otpCode);

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/otp/verify")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempTokenForOtp)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(verifyRequest)
                    .exchange()
                    .expectStatus().isOk();

            // 6. 1차 로그인
            AdminLoginRequest loginRequest = new AdminLoginRequest(email, password);

            String loginResponse = webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(loginRequest)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .returnResult()
                    .getResponseBody();

            String tempToken = extractTempToken(loginResponse);

            // 7. 2차 로그인 (OTP)
            String newOtpCode = generateOtpCode(secret);
            OtpLoginRequest otpLoginRequest = new OtpLoginRequest(tempToken, newOtpCode);

            webTestClient.post()
                    .uri(AUTH_BASE_URL + "/login/otp")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(otpLoginRequest)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.accessToken").isNotEmpty();
        }
    }

    // Helper methods

    private Admin createAdmin(String email, String name) {
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(false)
                .otpEnabled(false)
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    private Admin createVerifiedAdmin(String email, String name) {
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(true)
                .otpEnabled(false)
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    private Admin createAdminWithOtpSecret(String email, String name, String otpSecret) {
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(true)
                .otpEnabled(false)
                .otpSecret(otpSecret)
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    private Admin createFullySetupAdmin(String email, String name, String password) {
        String secret = otpService.generateSecret();
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(true)
                .otpEnabled(true)
                .otpSecret(secret)
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    private Admin createFullySetupAdminWithSecret(String email, String name, String password, String secret) {
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(true)
                .otpEnabled(true)
                .otpSecret(secret)
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    @Autowired
    private org.mesik.admin.service.AdminJwtService adminJwtService;

    private String generateTempToken(Admin admin) {
        return adminJwtService.generateTempToken(admin);
    }

    private String generateOtpCode(String secret) {
        try {
            DefaultCodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6);
            SystemTimeProvider timeProvider = new SystemTimeProvider();
            long currentBucket = Math.floorDiv(timeProvider.getTime(), 30);
            return codeGenerator.generate(secret, currentBucket);
        } catch (Exception e) {
            throw new RuntimeException("OTP 코드 생성 실패", e);
        }
    }

    private String extractTempToken(String responseBody) {
        try {
            Map<String, Object> response = objectMapper.readValue(responseBody, new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            return (String) data.get("tempToken");
        } catch (Exception e) {
            throw new RuntimeException("tempToken 추출 실패", e);
        }
    }

    private String extractOtpSecret(String responseBody) {
        try {
            Map<String, Object> response = objectMapper.readValue(responseBody, new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            return (String) data.get("secret");
        } catch (Exception e) {
            throw new RuntimeException("OTP secret 추출 실패", e);
        }
    }
}
