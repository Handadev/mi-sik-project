package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.domain.entity.Report;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.mesik.admin.dto.response.ReportDetailResponse;
import org.mesik.admin.dto.response.ReportListResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.repository.ReportRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    public Mono<ReportListResponse> getReports(int page, int size, String statusFilter, String targetTypeFilter) {
        var pageable = PageRequest.of(page, size);
        ReportStatus status = statusFilter != null ? ReportStatus.valueOf(statusFilter) : null;
        ReportTargetType targetType = targetTypeFilter != null ? ReportTargetType.valueOf(targetTypeFilter) : null;

        var reportsFlux = getReportsFlux(status, targetType, pageable);
        var countMono = getCountMono(status, targetType);

        return Mono.zip(reportsFlux.collectList(), countMono)
                .map(tuple -> {
                    var reports = tuple.getT1();
                    var totalElements = tuple.getT2();
                    int totalPages = (int) Math.ceil((double) totalElements / size);

                    return new ReportListResponse(
                            reports.stream().map(this::toReportItem).toList(),
                            new ReportListResponse.PageInfo(
                                    page,
                                    size,
                                    totalElements,
                                    totalPages,
                                    page < totalPages - 1,
                                    page > 0
                            )
                    );
                })
                .doOnSuccess(response -> log.debug("신고 목록 조회 성공: {} 건", response.reports().size()));
    }

    private reactor.core.publisher.Flux<Report> getReportsFlux(ReportStatus status, ReportTargetType targetType,
                                                                 org.springframework.data.domain.Pageable pageable) {
        if (status != null && targetType != null) {
            return reportRepository.findByStatusAndTargetTypeOrderByCreatedAtDesc(status, targetType, pageable);
        } else if (status != null) {
            return reportRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else if (targetType != null) {
            return reportRepository.findByTargetTypeOrderByCreatedAtDesc(targetType, pageable);
        } else {
            return reportRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
    }

    private Mono<Long> getCountMono(ReportStatus status, ReportTargetType targetType) {
        if (status != null && targetType != null) {
            return reportRepository.countByStatusAndTargetType(status, targetType);
        } else if (status != null) {
            return reportRepository.countByStatus(status);
        } else if (targetType != null) {
            return reportRepository.countByTargetType(targetType);
        } else {
            return reportRepository.countAll();
        }
    }

    public Mono<ReportDetailResponse> getReportById(long reportId) {
        return reportRepository.findById(reportId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REPORT_NOT_FOUND)))
                .map(this::toReportDetailResponse)
                .doOnSuccess(response -> log.debug("신고 상세 조회 성공: reportId={}", reportId));
    }

    public Mono<ReportDetailResponse> processReport(long reportId, String action, String resolutionNote, long adminId) {
        return reportRepository.findById(reportId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REPORT_NOT_FOUND)))
                .flatMap(report -> {
                    if (!report.isPending()) {
                        return Mono.error(new BusinessException(ErrorCode.REPORT_ALREADY_PROCESSED));
                    }

                    if ("RESOLVE".equals(action)) {
                        report.resolve(adminId, resolutionNote);
                    } else if ("REJECT".equals(action)) {
                        report.reject(adminId, resolutionNote);
                    }

                    return reportRepository.save(report);
                })
                .map(this::toReportDetailResponse)
                .doOnSuccess(response -> log.info("신고 처리 성공: reportId={}, action={}, adminId={}",
                        reportId, action, adminId));
    }

    private ReportListResponse.ReportItem toReportItem(Report report) {
        return new ReportListResponse.ReportItem(
                report.getId(),
                report.getReporterId(),
                report.getTargetType().name(),
                report.getTargetId(),
                report.getReason().name(),
                report.getStatus().name(),
                report.getCreatedAt()
        );
    }

    private ReportDetailResponse toReportDetailResponse(Report report) {
        return new ReportDetailResponse(
                report.getId(),
                report.getReporterId(),
                report.getTargetType().name(),
                report.getTargetId(),
                report.getReason().name(),
                report.getDescription(),
                report.getStatus().name(),
                report.getProcessedBy(),
                report.getProcessedAt(),
                report.getResolutionNote(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}
