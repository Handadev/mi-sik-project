package org.mesik.user.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * JWT RSA 키 로드 설정
 * Base64 인코딩된 PEM 키를 RSA 키 객체로 변환
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class JwtKeyConfig {

    private final JwtProperties jwtProperties;

    @Bean
    public RSAPrivateKey rsaPrivateKey() {
        String privateKeyBase64 = jwtProperties.getPrivateKey();

        if (privateKeyBase64 == null || privateKeyBase64.isBlank()) {
            throw new IllegalStateException("Private key is not configured");
        }

        try {
            String privateKeyPem = new String(Base64.getDecoder().decode(privateKeyBase64));
            String privateKeyContent = privateKeyPem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(privateKeyContent);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
        } catch (Exception e) {
            log.error("Failed to load RSA private key", e);
            throw new IllegalStateException("Failed to load RSA private key", e);
        }
    }

    @Bean
    public RSAPublicKey rsaPublicKey() {
        String publicKeyBase64 = jwtProperties.getPublicKey();

        if (publicKeyBase64 == null || publicKeyBase64.isBlank()) {
            throw new IllegalStateException("Public key is not configured");
        }

        try {
            String publicKeyPem = new String(Base64.getDecoder().decode(publicKeyBase64));
            String publicKeyContent = publicKeyPem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(publicKeyContent);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPublicKey) keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            log.error("Failed to load RSA public key", e);
            throw new IllegalStateException("Failed to load RSA public key", e);
        }
    }
}
