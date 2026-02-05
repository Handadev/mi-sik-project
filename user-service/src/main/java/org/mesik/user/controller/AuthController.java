package org.mesik.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.user.config.CookieProperties;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.ApiResponse;
import org.mesik.user.dto.response.OAuthUrlResponse;
import org.mesik.user.dto.response.TokenResponse;
import org.mesik.user.service.AuthService;
import org.mesik.user.service.OAuthService;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";
    private static final String COOKIE_PATH = "/api/v1/auth";
    private static final Duration REFRESH_TOKEN_MAX_AGE = Duration.ofDays(7);

    private final AuthService authService;
    private final OAuthService oAuthService;
    private final CookieProperties cookieProperties;

    @PostMapping("/signup")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> signup(
            @Valid @RequestBody SignupRequest request,
            ServerWebExchange exchange) {
        return authService.signup(request)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity
                            .status(HttpStatus.CREATED)
                            .body(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> login(
            @Valid @RequestBody LoginRequest request,
            ServerWebExchange exchange) {
        return authService.login(request)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity.ok(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<ApiResponse<Void>>> logout(ServerWebExchange exchange) {
        String refreshToken = getRefreshTokenFromCookie(exchange.getRequest());
        String accessToken = getAccessTokenFromHeader(exchange.getRequest());
        clearRefreshTokenCookie(exchange);

        return authService.logout(refreshToken, accessToken)
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success(null, "로그아웃 되었습니다"))));
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> refresh(ServerWebExchange exchange) {
        String refreshToken = getRefreshTokenFromCookie(exchange.getRequest());

        return authService.refreshTokens(refreshToken)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity.ok(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    /**
     * Google OAuth 로그인 시작
     * Authorization URL을 반환하여 프론트엔드에서 리다이렉트 처리
     */
    @GetMapping("/oauth/google")
    public Mono<ResponseEntity<ApiResponse<OAuthUrlResponse>>> googleOAuthStart() {
        String authUrl = oAuthService.getGoogleAuthorizationUrl();
        return Mono.just(ResponseEntity.ok(ApiResponse.success(new OAuthUrlResponse(authUrl))));
    }

    /**
     * Google OAuth 콜백 처리
     * Authorization Code를 받아 토큰 교환 및 사용자 처리
     */
    @GetMapping("/oauth/google/callback")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> googleOAuthCallback(
            @RequestParam("code") String code,
            @RequestParam(value = "state", required = false) String state,
            ServerWebExchange exchange) {

        return authService.processGoogleOAuth(code)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity.ok(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    /**
     * Refresh Token Cookie 설정
     */
    private void setRefreshTokenCookie(ServerWebExchange exchange, String token) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE, token)
                .httpOnly(true)
                .secure(cookieProperties.isSecure())
                .sameSite(cookieProperties.getSameSite())
                .path(COOKIE_PATH)
                .maxAge(REFRESH_TOKEN_MAX_AGE)
                .build();

        exchange.getResponse().addCookie(cookie);
    }

    /**
     * Refresh Token Cookie에서 토큰 추출
     */
    private String getRefreshTokenFromCookie(ServerHttpRequest request) {
        HttpCookie cookie = request.getCookies().getFirst(REFRESH_TOKEN_COOKIE);
        return cookie != null ? cookie.getValue() : null;
    }

    /**
     * Refresh Token Cookie 삭제
     */
    private void clearRefreshTokenCookie(ServerWebExchange exchange) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(cookieProperties.isSecure())
                .sameSite(cookieProperties.getSameSite())
                .path(COOKIE_PATH)
                .maxAge(0)
                .build();

        exchange.getResponse().addCookie(cookie);
    }

    /**
     * Authorization 헤더에서 Access Token 추출
     */
    private String getAccessTokenFromHeader(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
