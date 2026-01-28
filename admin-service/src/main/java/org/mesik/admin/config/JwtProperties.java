package org.mesik.admin.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    private String privateKey;

    private String publicKey;

    private Duration accessTokenExpiry = Duration.ofMinutes(30);

    private Duration tempTokenExpiry = Duration.ofMinutes(5);

    private Duration refreshTokenExpiry = Duration.ofDays(1);

    private Duration inactivityTimeout = Duration.ofMinutes(30);

    public long getAccessTokenExpirySeconds() {
        return accessTokenExpiry.toSeconds();
    }

    public long getTempTokenExpirySeconds() {
        return tempTokenExpiry.toSeconds();
    }

    public long getRefreshTokenExpirySeconds() {
        return refreshTokenExpiry.toSeconds();
    }

    public long getInactivityTimeoutSeconds() {
        return inactivityTimeout.toSeconds();
    }
}
