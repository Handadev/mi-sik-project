package org.mesik.user.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtKeyConfig 테스트")
class JwtKeyConfigTest {

    private JwtKeyConfig jwtKeyConfig;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() throws IOException {
        jwtProperties = new JwtProperties();

        // 테스트용 키 파일 로드
        Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
        Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");

        String privateKeyContent = Files.readString(privateKeyPath);
        String publicKeyContent = Files.readString(publicKeyPath);

        jwtProperties.setPrivateKey(Base64.getEncoder().encodeToString(privateKeyContent.getBytes()));
        jwtProperties.setPublicKey(Base64.getEncoder().encodeToString(publicKeyContent.getBytes()));

        jwtKeyConfig = new JwtKeyConfig(jwtProperties);
    }

    @Test
    @DisplayName("RSA 개인키가 올바르게 로드된다")
    void should_load_rsa_private_key() {
        RSAPrivateKey privateKey = jwtKeyConfig.rsaPrivateKey();

        assertThat(privateKey).isNotNull();
        assertThat(privateKey.getAlgorithm()).isEqualTo("RSA");
    }

    @Test
    @DisplayName("RSA 공개키가 올바르게 로드된다")
    void should_load_rsa_public_key() {
        RSAPublicKey publicKey = jwtKeyConfig.rsaPublicKey();

        assertThat(publicKey).isNotNull();
        assertThat(publicKey.getAlgorithm()).isEqualTo("RSA");
    }

    @Test
    @DisplayName("개인키가 비어있으면 예외가 발생한다")
    void should_throw_exception_when_private_key_is_empty() {
        jwtProperties.setPrivateKey("");
        JwtKeyConfig config = new JwtKeyConfig(jwtProperties);

        assertThatThrownBy(config::rsaPrivateKey)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Private key");
    }

    @Test
    @DisplayName("공개키가 비어있으면 예외가 발생한다")
    void should_throw_exception_when_public_key_is_empty() {
        jwtProperties.setPublicKey("");
        JwtKeyConfig config = new JwtKeyConfig(jwtProperties);

        assertThatThrownBy(config::rsaPublicKey)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Public key");
    }

    @Test
    @DisplayName("개인키와 공개키가 쌍으로 동작한다")
    void should_work_as_key_pair() {
        RSAPrivateKey privateKey = jwtKeyConfig.rsaPrivateKey();
        RSAPublicKey publicKey = jwtKeyConfig.rsaPublicKey();

        // 키 크기 확인 (2048 bit)
        assertThat(privateKey.getModulus().bitLength()).isGreaterThanOrEqualTo(2048);
        assertThat(publicKey.getModulus().bitLength()).isGreaterThanOrEqualTo(2048);

        // 동일한 modulus를 가져야 함
        assertThat(privateKey.getModulus()).isEqualTo(publicKey.getModulus());
    }
}
