package org.mesik.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 설정 프로퍼티
 * application.yml의 jwt.* 설정을 바인딩
 * Gateway는 토큰 검증만 수행하므로 공개키만 필요
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    /**
     * RSA 공개키 (Base64 인코딩된 PEM)
     */
    private String publicKey;
}
