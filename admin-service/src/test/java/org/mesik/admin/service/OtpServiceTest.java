package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.admin.config.OtpProperties;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OtpService 테스트")
class OtpServiceTest {

    private OtpService otpService;
    private OtpProperties otpProperties;

    @BeforeEach
    void setUp() {
        otpProperties = new OtpProperties();
        otpProperties.setIssuer("MatzipAdmin");
        otpProperties.setTimeStep(30);
        otpProperties.setCodeDigits(6);

        otpService = new OtpService(otpProperties);
    }

    @Nested
    @DisplayName("generateSecret 메서드")
    class GenerateSecretTest {

        @Test
        @DisplayName("Base32 인코딩된 Secret을 생성한다")
        void should_generate_base32_secret() {
            String secret = otpService.generateSecret();

            assertThat(secret).isNotBlank();
            assertThat(secret.length()).isGreaterThanOrEqualTo(16);
        }

        @Test
        @DisplayName("매번 다른 Secret을 생성한다")
        void should_generate_unique_secrets() {
            String secret1 = otpService.generateSecret();
            String secret2 = otpService.generateSecret();

            assertThat(secret1).isNotEqualTo(secret2);
        }
    }

    @Nested
    @DisplayName("generateQrCodeImage 메서드")
    class GenerateQrCodeImageTest {

        @Test
        @DisplayName("QR코드 이미지를 Base64로 생성한다")
        void should_generate_qr_code_as_base64() {
            String secret = otpService.generateSecret();

            String qrCode = otpService.generateQrCodeImage("admin@test.com", secret);

            assertThat(qrCode).isNotBlank();
            assertThat(qrCode).startsWith("data:image/png;base64,");
        }
    }

    @Nested
    @DisplayName("verifyCode 메서드")
    class VerifyCodeTest {

        @Test
        @DisplayName("잘못된 코드는 false를 반환한다")
        void should_return_false_for_invalid_code() {
            String secret = otpService.generateSecret();

            boolean result = otpService.verifyCode(secret, "000000");

            // 대부분의 경우 000000이 유효하지 않음
            // 실제로는 현재 시간 기반으로 검증해야 함
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("null secret은 false를 반환한다")
        void should_return_false_for_null_secret() {
            boolean result = otpService.verifyCode(null, "123456");

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("generateTotpUri 메서드")
    class GenerateTotpUriTest {

        @Test
        @DisplayName("TOTP URI를 올바르게 생성한다")
        void should_generate_valid_totp_uri() {
            String secret = "JBSWY3DPEHPK3PXP";

            String uri = otpService.generateTotpUri("admin@test.com", secret);

            assertThat(uri).startsWith("otpauth://totp/");
            assertThat(uri).contains("MatzipAdmin");
            assertThat(uri).contains("admin%40test.com"); // URL 인코딩된 이메일
            assertThat(uri).contains("secret=" + secret);
        }
    }
}
