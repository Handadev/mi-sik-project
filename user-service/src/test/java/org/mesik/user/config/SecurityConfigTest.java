package org.mesik.user.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("SecurityConfig 테스트")
@TestPropertySource(properties = {
        "jwt.private-key=${TEST_JWT_PRIVATE_KEY}",
        "jwt.public-key=${TEST_JWT_PUBLIC_KEY}"
})
class SecurityConfigTest {

    static {
        try {
            Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
            Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");
            String privateKeyContent = Files.readString(privateKeyPath);
            String publicKeyContent = Files.readString(publicKeyPath);
            System.setProperty("TEST_JWT_PRIVATE_KEY", Base64.getEncoder().encodeToString(privateKeyContent.getBytes()));
            System.setProperty("TEST_JWT_PUBLIC_KEY", Base64.getEncoder().encodeToString(publicKeyContent.getBytes()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test JWT keys", e);
        }
    }

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("PasswordEncoder Bean이 존재해야 한다")
    void should_have_password_encoder_bean() {
        assertThat(passwordEncoder).isNotNull();
    }

    @Test
    @DisplayName("비밀번호를 BCrypt로 암호화할 수 있다")
    void should_encode_password_with_bcrypt() {
        String rawPassword = "TestPassword123!";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword).isNotEqualTo(rawPassword);
        assertThat(encodedPassword).startsWith("$2");
    }

    @Test
    @DisplayName("암호화된 비밀번호를 검증할 수 있다")
    void should_verify_encoded_password() {
        String rawPassword = "TestPassword123!";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(passwordEncoder.matches(rawPassword, encodedPassword)).isTrue();
        assertThat(passwordEncoder.matches("WrongPassword", encodedPassword)).isFalse();
    }

    @Test
    @DisplayName("동일한 비밀번호도 매번 다르게 암호화된다")
    void should_encode_same_password_differently() {
        String rawPassword = "TestPassword123!";
        String encodedPassword1 = passwordEncoder.encode(rawPassword);
        String encodedPassword2 = passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword1).isNotEqualTo(encodedPassword2);
        assertThat(passwordEncoder.matches(rawPassword, encodedPassword1)).isTrue();
        assertThat(passwordEncoder.matches(rawPassword, encodedPassword2)).isTrue();
    }
}
