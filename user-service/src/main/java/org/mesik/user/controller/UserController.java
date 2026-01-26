package org.mesik.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.user.dto.request.DeleteAccountRequest;
import org.mesik.user.dto.request.PasswordChangeRequest;
import org.mesik.user.dto.request.UserUpdateRequest;
import org.mesik.user.dto.response.ApiResponse;
import org.mesik.user.dto.response.UserResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.service.JwtService;
import org.mesik.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final UserService userService;
    private final JwtService jwtService;

    /**
     * 내 정보 조회
     * GET /api/v1/users/me
     */
    @GetMapping("/me")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> getMyProfile(ServerHttpRequest request) {
        return extractUserId(request)
                .flatMap(userService::getMyProfile)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    /**
     * 내 정보 수정
     * PUT /api/v1/users/me
     */
    @PutMapping("/me")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> updateMyProfile(
            ServerHttpRequest request,
            @Valid @RequestBody UserUpdateRequest updateRequest) {
        return extractUserId(request)
                .flatMap(userId -> userService.updateMyProfile(userId, updateRequest))
                .map(response -> ResponseEntity.ok(ApiResponse.success(response, "프로필이 수정되었습니다")));
    }

    /**
     * 비밀번호 변경
     * PUT /api/v1/users/me/password
     */
    @PutMapping("/me/password")
    public Mono<ResponseEntity<ApiResponse<Void>>> changePassword(
            ServerHttpRequest request,
            @Valid @RequestBody PasswordChangeRequest passwordRequest) {
        return extractUserId(request)
                .flatMap(userId -> userService.changePassword(userId, passwordRequest))
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success(null, "비밀번호가 변경되었습니다. 다시 로그인해주세요"))));
    }

    /**
     * 회원 탈퇴
     * DELETE /api/v1/users/me
     */
    @DeleteMapping("/me")
    public Mono<ResponseEntity<ApiResponse<Void>>> deleteAccount(
            ServerHttpRequest request,
            @Valid @RequestBody DeleteAccountRequest deleteRequest) {
        return extractUserId(request)
                .flatMap(userId -> userService.deleteAccount(userId, deleteRequest))
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success(null, "회원 탈퇴가 완료되었습니다"))));
    }

    /**
     * Authorization 헤더에서 JWT 토큰을 추출하고 userId를 반환
     */
    private Mono<Long> extractUserId(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "인증 토큰이 필요합니다"));
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            Long userId = jwtService.getUserIdFromToken(token);
            return Mono.just(userId);
        } catch (Exception e) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "유효하지 않은 토큰입니다"));
        }
    }
}
