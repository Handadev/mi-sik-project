package org.mesik.user.repository;

import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {

    Mono<User> findByEmail(String email);

    Mono<User> findByProviderAndProviderId(AuthProvider provider, String providerId);

    Mono<Boolean> existsByEmail(String email);

    // gRPC 서버용 메서드
    Flux<User> findByStatus(UserStatus status);

    Mono<Long> countByStatus(UserStatus status);

    Flux<User> findByNicknameContainingOrEmailContaining(String nickname, String email);

    // [Stats] 기간별 가입자 수
    @Query("SELECT DATE_FORMAT(created_at, :format) as date_label, COUNT(*) as cnt FROM users WHERE created_at BETWEEN :startDate AND :endDate GROUP BY date_label ORDER BY date_label")
    Flux<DateLabelCount> countByDateRange(LocalDateTime startDate, LocalDateTime endDate, String format);

    record DateLabelCount(String dateLabel, Long cnt) {}
}
