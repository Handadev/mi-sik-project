package org.mesik.user.repository;

import org.mesik.user.domain.entity.RefreshToken;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public interface RefreshTokenRepository extends R2dbcRepository<RefreshToken, Long> {

    Mono<RefreshToken> findByToken(String token);

    Flux<RefreshToken> findByUserId(Long userId);

    Mono<Void> deleteByUserId(Long userId);

    Mono<Void> deleteByToken(String token);

    /**
     * 만료된 Refresh Token을 삭제합니다.
     *
     * @param expirationTime 만료 기준 시간
     * @return 삭제된 토큰 수
     */
    @Modifying
    @Query("DELETE FROM refresh_tokens WHERE expires_at < :expirationTime")
    Mono<Long> deleteByExpiresAtBefore(LocalDateTime expirationTime);
}
