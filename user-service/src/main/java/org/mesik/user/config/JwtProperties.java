package org.mesik.user.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * JWT 설정 프로퍼티
 * application.yml의 jwt.* 설정을 바인딩
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    /**
     * RSA 개인키 (Base64 인코딩)
     */
    private String privateKey;

    /**
     * RSA 공개키 (Base64 인코딩)
     */
    private String publicKey;

    /**
     * Access Token 만료 시간 (기본: 15분)
     */
    private Duration accessTokenExpiry = Duration.ofMinutes(15);

    /**
     * Refresh Token 만료 시간 (기본: 7일)
     */
    private Duration refreshTokenExpiry = Duration.ofDays(7);

    /**
     * Access Token 만료 시간을 초 단위로 반환
     */
    public long getAccessTokenExpirySeconds() {
        return accessTokenExpiry.toSeconds();
    }

    /**
     * Refresh Token 만료 시간을 초 단위로 반환
     */
    public long getRefreshTokenExpirySeconds() {
        return refreshTokenExpiry.toSeconds();
    }
}
