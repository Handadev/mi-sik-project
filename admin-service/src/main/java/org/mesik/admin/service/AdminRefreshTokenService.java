package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.config.JwtProperties;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.entity.AdminRefreshToken;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.repository.AdminRefreshTokenRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminRefreshTokenService {

    private final AdminRefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    public Mono<AdminRefreshToken> createRefreshToken(Admin admin) {
        return refreshTokenRepository.deleteByAdminId(admin.getId())
                .then(Mono.defer(() -> {
                    LocalDateTime now = LocalDateTime.now();
                    AdminRefreshToken refreshToken = AdminRefreshToken.builder()
                            .adminId(admin.getId())
                            .token(UUID.randomUUID().toString())
                            .expiresAt(now.plus(jwtProperties.getRefreshTokenExpiry()))
                            .lastActivityAt(now)
                            .createdAt(now)
                            .build();

                    return refreshTokenRepository.save(refreshToken);
                }));
    }

    public Mono<AdminRefreshToken> validateRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
        }

        return refreshTokenRepository.findByToken(token)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN)))
                .flatMap(refreshToken -> {
                    if (refreshToken.isExpired()) {
                        return refreshTokenRepository.deleteByToken(token)
                                .then(Mono.error(new BusinessException(ErrorCode.TOKEN_EXPIRED)));
                    }
                    return Mono.just(refreshToken);
                });
    }

    public Mono<AdminRefreshToken> checkInactivity(AdminRefreshToken refreshToken) {
        int inactivityMinutes = (int) jwtProperties.getInactivityTimeout().toMinutes();

        if (refreshToken.isInactive(inactivityMinutes)) {
            log.debug("Session inactive for admin: {}", refreshToken.getAdminId());
            return refreshTokenRepository.deleteByToken(refreshToken.getToken())
                    .then(Mono.error(new BusinessException(ErrorCode.SESSION_INACTIVE)));
        }

        return Mono.just(refreshToken);
    }

    public Mono<AdminRefreshToken> rotateRefreshToken(String oldToken) {
        return validateRefreshToken(oldToken)
                .flatMap(this::checkInactivity)
                .flatMap(oldRefreshToken -> {
                    Long adminId = oldRefreshToken.getAdminId();

                    return refreshTokenRepository.deleteByToken(oldToken)
                            .then(Mono.defer(() -> {
                                LocalDateTime now = LocalDateTime.now();
                                AdminRefreshToken newToken = AdminRefreshToken.builder()
                                        .adminId(adminId)
                                        .token(UUID.randomUUID().toString())
                                        .expiresAt(now.plus(jwtProperties.getRefreshTokenExpiry()))
                                        .lastActivityAt(now)
                                        .createdAt(now)
                                        .build();

                                return refreshTokenRepository.save(newToken);
                            }));
                });
    }

    public Mono<AdminRefreshToken> updateLastActivity(AdminRefreshToken refreshToken) {
        AdminRefreshToken updated = refreshToken.updateLastActivity();
        return refreshTokenRepository.save(updated);
    }

    public Mono<Void> deleteByAdminId(Long adminId) {
        return refreshTokenRepository.deleteByAdminId(adminId);
    }

    public Mono<Void> deleteByToken(String token) {
        return refreshTokenRepository.deleteByToken(token);
    }
}
