package org.mesik.admin.repository;

import org.mesik.admin.domain.entity.Admin;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface AdminRepository extends R2dbcRepository<Admin, Long> {

    Mono<Admin> findByEmail(String email);

    Mono<Boolean> existsByEmail(String email);

    Mono<Admin> findByEmailVerifyToken(String token);
}
