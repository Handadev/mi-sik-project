package org.mesik.admin.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "mail")
@Getter
@Setter
public class MailProperties {

    private String fromAddress = "noreply@matzip.com";

    private String fromName = "맛집 관리자";

    private Duration verificationExpiry = Duration.ofHours(24);

    private String baseUrl = "http://localhost:3001";
}
