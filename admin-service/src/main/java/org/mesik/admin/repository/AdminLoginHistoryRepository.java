package org.mesik.admin.repository;

import org.mesik.admin.domain.entity.AdminLoginHistory;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

public interface AdminLoginHistoryRepository extends R2dbcRepository<AdminLoginHistory, Long> {

    Flux<AdminLoginHistory> findByAdminIdOrderByCreatedAtDesc(Long adminId);
}
