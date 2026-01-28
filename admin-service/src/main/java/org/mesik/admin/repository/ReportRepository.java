package org.mesik.admin.repository;

import org.mesik.admin.domain.entity.Report;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReportRepository extends ReactiveCrudRepository<Report, Long> {

    Flux<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Flux<Report> findByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);

    Flux<Report> findByTargetTypeOrderByCreatedAtDesc(ReportTargetType targetType, Pageable pageable);

    Flux<Report> findByStatusAndTargetTypeOrderByCreatedAtDesc(ReportStatus status, ReportTargetType targetType, Pageable pageable);

    Mono<Long> countByStatus(ReportStatus status);

    Mono<Long> countByTargetType(ReportTargetType targetType);

    Mono<Long> countByStatusAndTargetType(ReportStatus status, ReportTargetType targetType);

    @Query("SELECT COUNT(*) FROM reports")
    Mono<Long> countAll();
}
