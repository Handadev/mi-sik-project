package org.mesik.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.config.CookieProperties;
import org.mesik.admin.dto.request.AdminLoginRequest;
import org.mesik.admin.dto.request.AdminSignupRequest;
import org.mesik.admin.dto.request.OtpLoginRequest;
import org.mesik.admin.dto.request.OtpVerifyRequest;
import org.mesik.admin.dto.response.AdminTokenResponse;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.OtpSetupResponse;
import org.mesik.admin.dto.response.TempTokenResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.service.AdminAuthService;
import org.mesik.admin.service.AdminJwtService;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final AdminJwtService adminJwtService;
    private final CookieProperties cookieProperties;

    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";
    private static final String COOKIE_PATH = "/api/v1/admin/auth";
    private static final Duration REFRESH_TOKEN_MAX_AGE = Duration.ofDays(1);

    @PostMapping("/signup")
    public Mono<ResponseEntity<ApiResponse<Void>>> signup(
            @Valid @RequestBody AdminSignupRequest request) {
        return adminAuthService.signup(request)
                .map(admin -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(ApiResponse.success("회원가입이 완료되었습니다. 이메일을 확인해주세요.")));
    }

    @PostMapping("/verify-email")
    public Mono<ResponseEntity<ApiResponse<Void>>> verifyEmail(
            @RequestParam String token) {
        return adminAuthService.verifyEmail(token)
                .map(admin -> ResponseEntity.ok(ApiResponse.success("이메일 인증이 완료되었습니다.")));
    }

    @PostMapping("/otp/setup")
    public Mono<ResponseEntity<ApiResponse<OtpSetupResponse>>> setupOtp(
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = extractAdminIdFromHeader(authHeader);
        return adminAuthService.setupOtp(adminId)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PostMapping("/otp/verify")
    public Mono<ResponseEntity<ApiResponse<Void>>> verifyOtp(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody OtpVerifyRequest request) {
        Long adminId = extractAdminIdFromHeader(authHeader);
        return adminAuthService.verifyOtp(adminId, request.otpCode())
                .map(admin -> ResponseEntity.ok(ApiResponse.success("OTP 설정이 완료되었습니다.")));
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<TempTokenResponse>>> login(
            @Valid @RequestBody AdminLoginRequest request,
            ServerHttpRequest httpRequest) {
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeaders().getFirst("User-Agent");

        return adminAuthService.login(request, ipAddress, userAgent)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PostMapping("/login/otp")
    public Mono<ResponseEntity<ApiResponse<AdminTokenResponse>>> loginOtp(
            @Valid @RequestBody OtpLoginRequest request,
            ServerHttpRequest httpRequest,
            ServerWebExchange exchange) {
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeaders().getFirst("User-Agent");

        return adminAuthService.loginOtp(request, ipAddress, userAgent)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity.ok(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<ApiResponse<AdminTokenResponse>>> refresh(
            ServerWebExchange exchange) {
        String refreshToken = getRefreshTokenFromCookie(exchange.getRequest());

        if (refreshToken == null || refreshToken.isBlank()) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
        }

        return adminAuthService.refreshTokens(refreshToken)
                .map(authResponse -> {
                    setRefreshTokenCookie(exchange, authResponse.refreshToken().getToken());
                    return ResponseEntity.ok(ApiResponse.success(authResponse.toTokenResponse()));
                });
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<ApiResponse<Void>>> logout(ServerWebExchange exchange) {
        String refreshToken = getRefreshTokenFromCookie(exchange.getRequest());
        clearRefreshTokenCookie(exchange);

        return adminAuthService.logout(refreshToken)
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success("로그아웃되었습니다."))));
    }

    private Long extractAdminIdFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        String token = authHeader.substring(7);
        adminJwtService.validateToken(token);
        return adminJwtService.getAdminIdFromToken(token);
    }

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

    private String getRefreshTokenFromCookie(ServerHttpRequest request) {
        HttpCookie cookie = request.getCookies().getFirst(REFRESH_TOKEN_COOKIE);
        return cookie != null ? cookie.getValue() : null;
    }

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

    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }

        var remoteAddress = request.getRemoteAddress();
        return remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown";
    }
}
