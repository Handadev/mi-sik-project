package org.mesik.user.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.user.dto.response.ApiResponse;
import org.mesik.user.dto.response.FavoriteListResponse;
import org.mesik.user.dto.response.FavoriteStatusResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.service.FavoriteService;
import org.mesik.user.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users/me/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;

    private final FavoriteService favoriteService;
    private final JwtService jwtService;

    /**
     * 즐겨찾기 목록 조회
     * GET /api/v1/users/me/favorites
     */
    @GetMapping
    public Mono<ResponseEntity<ApiResponse<FavoriteListResponse>>> getFavorites(
            ServerHttpRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return extractUserId(request)
                .flatMap(userId -> favoriteService.getFavorites(userId, page, size))
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    /**
     * 즐겨찾기 추가
     * POST /api/v1/users/me/favorites/{restaurantId}
     */
    @PostMapping("/{restaurantId}")
    public Mono<ResponseEntity<ApiResponse<Void>>> addFavorite(
            ServerHttpRequest request,
            @PathVariable String restaurantId) {
        return extractUserId(request)
                .flatMap(userId -> favoriteService.addFavorite(userId, restaurantId))
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success(null, "즐겨찾기에 추가되었습니다"))));
    }

    /**
     * 즐겨찾기 삭제
     * DELETE /api/v1/users/me/favorites/{restaurantId}
     */
    @DeleteMapping("/{restaurantId}")
    public Mono<ResponseEntity<ApiResponse<Void>>> removeFavorite(
            ServerHttpRequest request,
            @PathVariable String restaurantId) {
        return extractUserId(request)
                .flatMap(userId -> favoriteService.removeFavorite(userId, restaurantId))
                .then(Mono.just(ResponseEntity.ok(ApiResponse.success(null, "즐겨찾기에서 삭제되었습니다"))));
    }

    /**
     * 즐겨찾기 여부 확인
     * GET /api/v1/users/me/favorites/{restaurantId}
     */
    @GetMapping("/{restaurantId}")
    public Mono<ResponseEntity<ApiResponse<FavoriteStatusResponse>>> checkFavorite(
            ServerHttpRequest request,
            @PathVariable String restaurantId) {
        return extractUserId(request)
                .flatMap(userId -> favoriteService.isFavorite(userId, restaurantId))
                .map(isFavorite -> FavoriteStatusResponse.of(restaurantId, isFavorite))
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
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
