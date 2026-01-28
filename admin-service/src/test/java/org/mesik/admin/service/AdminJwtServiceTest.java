package org.mesik.admin.service;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.admin.config.JwtProperties;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("AdminJwtService 테스트")
class AdminJwtServiceTest {

    private AdminJwtService jwtService;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();

        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();

        jwtProperties = new JwtProperties();
        jwtProperties.setAccessTokenExpiry(Duration.ofMinutes(30));
        jwtProperties.setTempTokenExpiry(Duration.ofMinutes(5));

        jwtService = new AdminJwtService(privateKey, publicKey, jwtProperties);
    }

    private Admin createTestAdmin() {
        return Admin.builder()
                .id(1L)
                .email("admin@test.com")
                .role(AdminRole.ADMIN)
                .build();
    }

    @Nested
    @DisplayName("generateAccessToken 메서드")
    class GenerateAccessTokenTest {

        @Test
        @DisplayName("Access Token을 성공적으로 생성한다")
        void should_generate_access_token() {
            Admin admin = createTestAdmin();

            String token = jwtService.generateAccessToken(admin);

            assertThat(token).isNotBlank();
            assertThat(jwtService.validateToken(token)).isTrue();
        }

        @Test
        @DisplayName("Access Token에 관리자 정보가 포함된다")
        void should_include_admin_info_in_token() {
            Admin admin = createTestAdmin();

            String token = jwtService.generateAccessToken(admin);
            Claims claims = jwtService.getClaims(token);

            assertThat(claims.getSubject()).isEqualTo("1");
            assertThat(claims.get("email", String.class)).isEqualTo("admin@test.com");
            assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
            assertThat(claims.get("tokenType", String.class)).isEqualTo("ACCESS");
        }
    }

    @Nested
    @DisplayName("generateTempToken 메서드")
    class GenerateTempTokenTest {

        @Test
        @DisplayName("Temp Token을 성공적으로 생성한다")
        void should_generate_temp_token() {
            Admin admin = createTestAdmin();

            String token = jwtService.generateTempToken(admin);

            assertThat(token).isNotBlank();
            assertThat(jwtService.validateToken(token)).isTrue();
        }

        @Test
        @DisplayName("Temp Token에 OTP_REQUIRED 타입이 포함된다")
        void should_include_otp_required_type() {
            Admin admin = createTestAdmin();

            String token = jwtService.generateTempToken(admin);
            Claims claims = jwtService.getClaims(token);

            assertThat(claims.get("tokenType", String.class)).isEqualTo("TEMP");
        }
    }

    @Nested
    @DisplayName("validateToken 메서드")
    class ValidateTokenTest {

        @Test
        @DisplayName("유효한 토큰은 true를 반환한다")
        void should_return_true_for_valid_token() {
            Admin admin = createTestAdmin();
            String token = jwtService.generateAccessToken(admin);

            assertThat(jwtService.validateToken(token)).isTrue();
        }

        @Test
        @DisplayName("빈 토큰은 예외를 발생시킨다")
        void should_throw_exception_for_empty_token() {
            assertThatThrownBy(() -> jwtService.validateToken(""))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> {
                        BusinessException be = (BusinessException) ex;
                        assertThat(be.getErrorCode()).isEqualTo(ErrorCode.INVALID_TOKEN);
                    });
        }

        @Test
        @DisplayName("잘못된 토큰은 예외를 발생시킨다")
        void should_throw_exception_for_invalid_token() {
            assertThatThrownBy(() -> jwtService.validateToken("invalid.token.here"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> {
                        BusinessException be = (BusinessException) ex;
                        assertThat(be.getErrorCode()).isEqualTo(ErrorCode.INVALID_TOKEN);
                    });
        }
    }

    @Nested
    @DisplayName("getAdminIdFromToken 메서드")
    class GetAdminIdFromTokenTest {

        @Test
        @DisplayName("토큰에서 관리자 ID를 추출한다")
        void should_extract_admin_id_from_token() {
            Admin admin = createTestAdmin();
            String token = jwtService.generateAccessToken(admin);

            Long adminId = jwtService.getAdminIdFromToken(token);

            assertThat(adminId).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("isTempToken 메서드")
    class IsTempTokenTest {

        @Test
        @DisplayName("Temp Token이면 true를 반환한다")
        void should_return_true_for_temp_token() {
            Admin admin = createTestAdmin();
            String token = jwtService.generateTempToken(admin);

            assertThat(jwtService.isTempToken(token)).isTrue();
        }

        @Test
        @DisplayName("Access Token이면 false를 반환한다")
        void should_return_false_for_access_token() {
            Admin admin = createTestAdmin();
            String token = jwtService.generateAccessToken(admin);

            assertThat(jwtService.isTempToken(token)).isFalse();
        }
    }
}
