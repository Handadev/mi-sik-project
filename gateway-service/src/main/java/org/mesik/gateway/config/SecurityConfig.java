package org.mesik.gateway.config;

import lombok.RequiredArgsConstructor;
import org.mesik.gateway.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Gateway 보안 설정
 * JWT 인증 필터를 SecurityWebFilterChain에 등록
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityProperties securityProperties;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .cors(Customizer.withDefaults())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // OPTIONS 요청 (CORS preflight) 허용
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 공개 경로
                        .pathMatchers(securityProperties.getPublicPaths().toArray(new String[0])).permitAll()
                        // GET 요청 레스토랑 조회 (비회원 허용)
                        .pathMatchers(HttpMethod.GET, "/api/v1/restaurants/**").permitAll()
                        // Actuator (헬스체크 및 Gateway routes)
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/actuator/gateway/**").permitAll()
                        // 나머지 요청은 인증 필요
                        .anyExchange().authenticated()
                )
                // JWT 인증 필터 등록 (AUTHENTICATION 순서에 배치)
                .addFilterAt(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }
}
