package org.mesik.user.service;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.user.config.JwtKeyConfig;
import org.mesik.user.config.JwtProperties;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtService 테스트")
class JwtServiceTest {

    private JwtService jwtService;
    private JwtProperties jwtProperties;
    private User testUser;

    @BeforeEach
    void setUp() throws IOException {
        jwtProperties = new JwtProperties();
        jwtProperties.setAccessTokenExpiry(Duration.ofMinutes(15));
        jwtProperties.setRefreshTokenExpiry(Duration.ofDays(7));

        // 테스트용 키 파일 로드
        Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
        Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");

        String privateKeyContent = Files.readString(privateKeyPath);
        String publicKeyContent = Files.readString(publicKeyPath);

        jwtProperties.setPrivateKey(Base64.getEncoder().encodeToString(privateKeyContent.getBytes()));
        jwtProperties.setPublicKey(Base64.getEncoder().encodeToString(publicKeyContent.getBytes()));

        JwtKeyConfig jwtKeyConfig = new JwtKeyConfig(jwtProperties);
        jwtService = new JwtService(
                jwtKeyConfig.rsaPrivateKey(),
                jwtKeyConfig.rsaPublicKey(),
                jwtProperties
        );

        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("테스트유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Access Token 생성 테스트")
    class GenerateAccessTokenTest {

        @Test
        @DisplayName("유효한 사용자로 Access Token을 생성한다")
        void should_generate_access_token_for_valid_user() {
            String token = jwtService.generateAccessToken(testUser);

            assertThat(token).isNotNull();
            assertThat(token).isNotBlank();
            assertThat(token.split("\\.")).hasSize(3); // JWT 형식 (header.payload.signature)
        }

        @Test
        @DisplayName("Access Token에 사용자 ID가 포함된다")
        void should_include_user_id_in_token() {
            String token = jwtService.generateAccessToken(testUser);
            Claims claims = jwtService.getClaims(token);

            assertThat(claims.getSubject()).isEqualTo("1");
        }

        @Test
        @DisplayName("Access Token에 이메일이 포함된다")
        void should_include_email_in_token() {
            String token = jwtService.generateAccessToken(testUser);
            Claims claims = jwtService.getClaims(token);

            assertThat(claims.get("email", String.class)).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("Access Token에 role이 USER로 설정된다")
        void should_include_role_in_token() {
            String token = jwtService.generateAccessToken(testUser);
            Claims claims = jwtService.getClaims(token);

            assertThat(claims.get("role", String.class)).isEqualTo("USER");
        }

        @Test
        @DisplayName("Access Token 만료 시간이 올바르게 설정된다")
        void should_set_correct_expiry_time() {
            String token = jwtService.generateAccessToken(testUser);
            Claims claims = jwtService.getClaims(token);

            long expiryTime = claims.getExpiration().getTime();
            long issuedTime = claims.getIssuedAt().getTime();
            long expectedExpiry = Duration.ofMinutes(15).toMillis();

            // 약간의 오차 허용 (1초)
            assertThat(expiryTime - issuedTime).isBetween(expectedExpiry - 1000, expectedExpiry + 1000);
        }
    }

    @Nested
    @DisplayName("Token 검증 테스트")
    class ValidateTokenTest {

        @Test
        @DisplayName("유효한 토큰 검증에 성공한다")
        void should_validate_valid_token() {
            String token = jwtService.generateAccessToken(testUser);

            boolean isValid = jwtService.validateToken(token);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("만료된 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_expired_token() throws IOException {
            // 만료 시간을 -1초로 설정
            JwtProperties expiredProperties = new JwtProperties();
            expiredProperties.setAccessTokenExpiry(Duration.ofSeconds(-1));

            Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
            Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");
            String privateKeyContent = Files.readString(privateKeyPath);
            String publicKeyContent = Files.readString(publicKeyPath);

            expiredProperties.setPrivateKey(Base64.getEncoder().encodeToString(privateKeyContent.getBytes()));
            expiredProperties.setPublicKey(Base64.getEncoder().encodeToString(publicKeyContent.getBytes()));

            JwtKeyConfig keyConfig = new JwtKeyConfig(expiredProperties);
            JwtService expiredJwtService = new JwtService(
                    keyConfig.rsaPrivateKey(),
                    keyConfig.rsaPublicKey(),
                    expiredProperties
            );

            String expiredToken = expiredJwtService.generateAccessToken(testUser);

            assertThatThrownBy(() -> jwtService.validateToken(expiredToken))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode()).isEqualTo(ErrorCode.TOKEN_EXPIRED));
        }

        @Test
        @DisplayName("잘못된 형식의 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_malformed_token() {
            assertThatThrownBy(() -> jwtService.validateToken("invalid.token.format"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode()).isEqualTo(ErrorCode.INVALID_TOKEN));
        }

        @Test
        @DisplayName("null 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_null_token() {
            assertThatThrownBy(() -> jwtService.validateToken(null))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode()).isEqualTo(ErrorCode.INVALID_TOKEN));
        }

        @Test
        @DisplayName("빈 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_empty_token() {
            assertThatThrownBy(() -> jwtService.validateToken(""))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode()).isEqualTo(ErrorCode.INVALID_TOKEN));
        }
    }

    @Nested
    @DisplayName("Claims 추출 테스트")
    class GetClaimsTest {

        @Test
        @DisplayName("유효한 토큰에서 Claims를 추출한다")
        void should_get_claims_from_valid_token() {
            String token = jwtService.generateAccessToken(testUser);

            Claims claims = jwtService.getClaims(token);

            assertThat(claims).isNotNull();
            assertThat(claims.getSubject()).isEqualTo("1");
            assertThat(claims.get("email")).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("토큰에서 userId를 추출한다")
        void should_extract_user_id_from_token() {
            String token = jwtService.generateAccessToken(testUser);

            Long userId = jwtService.getUserIdFromToken(token);

            assertThat(userId).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("만료 시간 테스트")
    class ExpiryTimeTest {

        @Test
        @DisplayName("Access Token 만료 시간을 초 단위로 반환한다")
        void should_return_access_token_expiry_in_seconds() {
            long expiry = jwtService.getAccessTokenExpiry();

            assertThat(expiry).isEqualTo(900L); // 15분 = 900초
        }
    }
}
