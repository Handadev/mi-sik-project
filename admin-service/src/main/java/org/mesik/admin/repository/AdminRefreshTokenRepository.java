package org.mesik.admin.repository;

import org.mesik.admin.domain.entity.AdminRefreshToken;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AdminRefreshTokenRepository extends R2dbcRepository<AdminRefreshToken, Long> {

    Mono<AdminRefreshToken> findByToken(String token);

    Flux<AdminRefreshToken> findByAdminId(Long adminId);

    Mono<Void> deleteByAdminId(Long adminId);

    Mono<Void> deleteByToken(String token);
}
