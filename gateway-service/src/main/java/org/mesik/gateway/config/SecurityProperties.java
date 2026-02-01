package org.mesik.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private List<String> publicPaths = List.of(
            "/api/v1/auth/signup",
            "/api/v1/auth/login",
            "/api/v1/auth/oauth/**",
            "/api/v1/auth/refresh",
            "/api/v1/admin/auth/**",
            "/api/v1/restaurants",
            "/api/v1/restaurants/{id}",
            "/api/v1/restaurants/nearby",
            "/api/v1/restaurants/search",
            "/actuator/health"
    );
}
