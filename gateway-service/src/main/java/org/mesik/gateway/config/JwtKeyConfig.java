package org.mesik.gateway.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * JWT RSA 공개키 로드 설정
 * Base64 인코딩된 PEM 키를 RSA 키 객체로 변환
 * Gateway는 토큰 검증만 수행하므로 공개키만 로드
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class JwtKeyConfig {

    private final JwtProperties jwtProperties;

    @Bean
    public RSAPublicKey rsaPublicKey() {
        String publicKeyBase64 = jwtProperties.getPublicKey();

        if (publicKeyBase64 == null || publicKeyBase64.isBlank()) {
            log.warn("JWT public key is not configured. JWT authentication will be disabled.");
            return null;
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

            log.info("RSA public key loaded successfully");
            return (RSAPublicKey) keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            log.error("Failed to load RSA public key", e);
            throw new IllegalStateException("Failed to load RSA public key", e);
        }
    }
}
