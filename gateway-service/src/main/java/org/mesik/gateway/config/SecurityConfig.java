package org.mesik.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${security.public-paths}")
    private List<String> publicPaths;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // 공개 경로
                        .pathMatchers(publicPaths.toArray(new String[0])).permitAll()
                        // GET 요청 레스토랑 조회 (비회원 허용)
                        .pathMatchers(HttpMethod.GET, "/api/v1/restaurants/**").permitAll()
                        // 나머지 요청은 인증 필요
                        .anyExchange().authenticated()
                )
                .build();
    }
}
