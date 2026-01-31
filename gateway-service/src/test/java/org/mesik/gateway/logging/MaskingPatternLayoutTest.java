package org.mesik.gateway.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 로그 마스킹 테스트
 * PRD 8.2.2 민감정보 로깅 - 비밀번호, 토큰 등 마스킹 처리 검증
 */
@DisplayName("MaskingPatternLayout 테스트")
class MaskingPatternLayoutTest {

    private MaskingPatternLayout layout;
    private LoggerContext context;
    private Logger logger;

    @BeforeEach
    void setUp() {
        context = new LoggerContext();
        layout = new MaskingPatternLayout();
        layout.setContext(context);
        layout.setPattern("%msg");
        layout.start();

        logger = context.getLogger(MaskingPatternLayoutTest.class);
    }

    private String maskMessage(String message) {
        LoggingEvent event = new LoggingEvent();
        event.setLoggerContext(context);
        event.setLevel(Level.INFO);
        event.setMessage(message);
        event.setLoggerName(logger.getName());
        return layout.doLayout(event);
    }

    @Nested
    @DisplayName("JSON 필드 마스킹 테스트")
    class JsonFieldMaskingTests {

        @Test
        @DisplayName("password 필드가 마스킹되어야 함")
        void password_shouldBeMasked() {
            String input = "{\"email\":\"test@example.com\",\"password\":\"secret123\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"password\": \"***MASKED***\"");
            assertThat(result).doesNotContain("secret123");
        }

        @Test
        @DisplayName("accessToken 필드가 마스킹되어야 함")
        void accessToken_shouldBeMasked() {
            String input = "{\"accessToken\":\"eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.xxx.yyy\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"accessToken\": \"***MASKED***\"");
            assertThat(result).doesNotContain("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9");
        }

        @Test
        @DisplayName("refreshToken 필드가 마스킹되어야 함")
        void refreshToken_shouldBeMasked() {
            String input = "{\"refreshToken\":\"refresh-token-value-12345\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"refreshToken\": \"***MASKED***\"");
            assertThat(result).doesNotContain("refresh-token-value-12345");
        }

        @Test
        @DisplayName("token 필드가 마스킹되어야 함")
        void token_shouldBeMasked() {
            String input = "{\"token\":\"some-token-value\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"token\": \"***MASKED***\"");
            assertThat(result).doesNotContain("some-token-value");
        }

        @Test
        @DisplayName("secret 필드가 마스킹되어야 함")
        void secret_shouldBeMasked() {
            String input = "{\"secret\":\"my-secret-key\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"secret\": \"***MASKED***\"");
            assertThat(result).doesNotContain("my-secret-key");
        }

        @Test
        @DisplayName("otpSecret 필드가 마스킹되어야 함")
        void otpSecret_shouldBeMasked() {
            String input = "{\"otpSecret\":\"JBSWY3DPEHPK3PXP\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"otpSecret\": \"***MASKED***\"");
            assertThat(result).doesNotContain("JBSWY3DPEHPK3PXP");
        }

        @Test
        @DisplayName("tempToken 필드가 마스킹되어야 함")
        void tempToken_shouldBeMasked() {
            String input = "{\"tempToken\":\"temp-token-for-otp\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"tempToken\": \"***MASKED***\"");
            assertThat(result).doesNotContain("temp-token-for-otp");
        }
    }

    @Nested
    @DisplayName("Bearer 토큰 마스킹 테스트")
    class BearerTokenMaskingTests {

        @Test
        @DisplayName("Bearer 토큰이 마스킹되어야 함")
        void bearerToken_shouldBeMasked() {
            String input = "Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiYWRtaW4iOnRydWV9.dyt0CoTl4WoVjAHI9Q";
            String result = maskMessage(input);

            assertThat(result).contains("Bearer ***MASKED***");
            assertThat(result).doesNotContain("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9");
        }
    }

    @Nested
    @DisplayName("쿼리 파라미터 마스킹 테스트")
    class QueryParamMaskingTests {

        @Test
        @DisplayName("password 쿼리 파라미터가 마스킹되어야 함")
        void passwordQueryParam_shouldBeMasked() {
            String input = "/api/login?email=test@example.com&password=secret123";
            String result = maskMessage(input);

            assertThat(result).contains("password=***MASKED***");
            assertThat(result).doesNotContain("secret123");
        }

        @Test
        @DisplayName("token 쿼리 파라미터가 마스킹되어야 함")
        void tokenQueryParam_shouldBeMasked() {
            String input = "/api/verify?token=abc123xyz&user=test";
            String result = maskMessage(input);

            assertThat(result).contains("token=***MASKED***");
            assertThat(result).doesNotContain("abc123xyz");
        }
    }

    @Nested
    @DisplayName("비마스킹 데이터 테스트")
    class NonMaskingTests {

        @Test
        @DisplayName("email 필드는 마스킹되지 않아야 함")
        void email_shouldNotBeMasked() {
            String input = "{\"email\":\"test@example.com\"}";
            String result = maskMessage(input);

            assertThat(result).contains("test@example.com");
        }

        @Test
        @DisplayName("일반 텍스트는 마스킹되지 않아야 함")
        void plainText_shouldNotBeMasked() {
            String input = "User logged in successfully";
            String result = maskMessage(input);

            assertThat(result).isEqualTo("User logged in successfully");
        }

        @Test
        @DisplayName("숫자 데이터는 마스킹되지 않아야 함")
        void numericData_shouldNotBeMasked() {
            String input = "{\"userId\":12345,\"status\":\"ACTIVE\"}";
            String result = maskMessage(input);

            assertThat(result).contains("12345");
            assertThat(result).contains("ACTIVE");
        }
    }

    @Nested
    @DisplayName("복합 데이터 마스킹 테스트")
    class ComplexDataMaskingTests {

        @Test
        @DisplayName("여러 민감 정보가 포함된 JSON이 모두 마스킹되어야 함")
        void multipleSensitiveFields_shouldAllBeMasked() {
            String input = "{\"email\":\"test@example.com\",\"password\":\"secret123\",\"accessToken\":\"jwt-token-value\",\"refreshToken\":\"refresh-token-value\"}";
            String result = maskMessage(input);

            assertThat(result).contains("\"password\": \"***MASKED***\"");
            assertThat(result).contains("\"accessToken\": \"***MASKED***\"");
            assertThat(result).contains("\"refreshToken\": \"***MASKED***\"");
            assertThat(result).contains("test@example.com"); // email은 마스킹 안 됨
            assertThat(result).doesNotContain("secret123");
            assertThat(result).doesNotContain("jwt-token-value");
            assertThat(result).doesNotContain("refresh-token-value");
        }
    }
}
