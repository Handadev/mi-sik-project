package org.mesik.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.ApiResponse;
import org.mesik.user.dto.response.TokenResponse;
import org.mesik.user.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> signup(
            @Valid @RequestBody SignupRequest request) {
        return authService.signup(request)
                .map(token -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(ApiResponse.success(token)));
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> login(
            @Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(token -> ResponseEntity.ok(ApiResponse.success(token)));
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<ApiResponse<Void>>> logout() {
        // Task 2.2에서 구현 예정 (Refresh Token 무효화)
        return Mono.just(ResponseEntity.ok(ApiResponse.success(null, "로그아웃 되었습니다")));
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> refresh() {
        // Task 2.2에서 구현 예정 (Token Rotation)
        return Mono.just(ResponseEntity.ok(ApiResponse.success(null)));
    }
}
