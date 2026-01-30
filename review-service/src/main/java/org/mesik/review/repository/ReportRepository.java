package org.mesik.review.repository;

import org.mesik.review.domain.Report;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReportRepository extends R2dbcRepository<Report, Long> {

    Flux<Report> findByStatus(ReportStatus status);

    Flux<Report> findByTargetTypeAndTargetId(ReportTargetType targetType, Long targetId);

    Mono<Boolean> existsByReporterIdAndTargetTypeAndTargetId(Long reporterId, ReportTargetType targetType, Long targetId);

    // gRPC 서버용 메서드
    Mono<Long> countByStatus(ReportStatus status);
}
