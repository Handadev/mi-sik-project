package org.mesik.user.repository;

import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {

    Mono<User> findByEmail(String email);

    Mono<User> findByProviderAndProviderId(AuthProvider provider, String providerId);

    Mono<Boolean> existsByEmail(String email);

    // gRPC 서버용 메서드
    Flux<User> findByStatus(UserStatus status);

    Mono<Long> countByStatus(UserStatus status);

    Flux<User> findByNicknameContainingOrEmailContaining(String nickname, String email);
}
