package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.config.JwtProperties;
import org.mesik.user.domain.entity.RefreshToken;
import org.mesik.user.domain.entity.User;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Refresh Token 관리 서비스
 * - UUID 형식 토큰 생성
 * - 단일 디바이스 정책 (사용자당 1개)
 * - Token Rotation 지원
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    /**
     * Refresh Token 생성
     * 기존 토큰 삭제 후 새 토큰 발급 (단일 디바이스 정책)
     *
     * @param user 사용자 엔티티
     * @return 생성된 RefreshToken
     */
    public Mono<RefreshToken> createRefreshToken(User user) {
        return refreshTokenRepository.deleteByUserId(user.getId())
                .then(Mono.defer(() -> {
                    RefreshToken refreshToken = RefreshToken.builder()
                            .userId(user.getId())
                            .token(UUID.randomUUID().toString())
                            .expiresAt(LocalDateTime.now().plus(jwtProperties.getRefreshTokenExpiry()))
                            .createdAt(LocalDateTime.now())
                            .build();

                    return refreshTokenRepository.save(refreshToken);
                }));
    }

    /**
     * Refresh Token 검증
     *
     * @param token 토큰 문자열
     * @return 유효한 RefreshToken
     * @throws BusinessException 토큰이 존재하지 않거나 만료되었을 때
     */
    public Mono<RefreshToken> validateRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "Refresh Token이 비어있습니다"));
        }

        return refreshTokenRepository.findByToken(token)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "유효하지 않은 Refresh Token입니다")))
                .flatMap(refreshToken -> {
                    if (refreshToken.isExpired()) {
                        return refreshTokenRepository.deleteByToken(token)
                                .then(Mono.error(new BusinessException(ErrorCode.TOKEN_EXPIRED, "Refresh Token이 만료되었습니다")));
                    }
                    return Mono.just(refreshToken);
                });
    }

    /**
     * Token Rotation
     * 기존 토큰 삭제 후 새 토큰 발급
     *
     * @param oldToken 기존 토큰 문자열
     * @return 새로 발급된 RefreshToken
     */
    public Mono<RefreshToken> rotateRefreshToken(String oldToken) {
        return refreshTokenRepository.findByToken(oldToken)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "유효하지 않은 Refresh Token입니다")))
                .flatMap(refreshToken -> {
                    if (refreshToken.isExpired()) {
                        return refreshTokenRepository.deleteByToken(oldToken)
                                .then(Mono.error(new BusinessException(ErrorCode.TOKEN_EXPIRED, "Refresh Token이 만료되었습니다")));
                    }

                    return refreshTokenRepository.deleteByToken(oldToken)
                            .then(Mono.defer(() -> {
                                RefreshToken newToken = RefreshToken.builder()
                                        .userId(refreshToken.getUserId())
                                        .token(UUID.randomUUID().toString())
                                        .expiresAt(LocalDateTime.now().plus(jwtProperties.getRefreshTokenExpiry()))
                                        .createdAt(LocalDateTime.now())
                                        .build();

                                return refreshTokenRepository.save(newToken);
                            }));
                });
    }

    /**
     * 사용자 ID로 모든 Refresh Token 삭제
     *
     * @param userId 사용자 ID
     */
    public Mono<Void> deleteByUserId(Long userId) {
        return refreshTokenRepository.deleteByUserId(userId);
    }

    /**
     * 토큰 문자열로 Refresh Token 삭제
     *
     * @param token 토큰 문자열
     */
    public Mono<Void> deleteByToken(String token) {
        return refreshTokenRepository.deleteByToken(token);
    }
}
