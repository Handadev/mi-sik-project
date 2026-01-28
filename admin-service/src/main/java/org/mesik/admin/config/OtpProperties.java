package org.mesik.admin.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "otp")
@Getter
@Setter
public class OtpProperties {

    private String issuer = "MatzipAdmin";

    private int timeStep = 30;

    private int codeDigits = 6;
}
