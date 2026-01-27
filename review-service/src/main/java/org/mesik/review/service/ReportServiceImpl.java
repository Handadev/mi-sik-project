package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import org.mesik.review.domain.Report;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;
import org.mesik.review.dto.request.ReportCreateRequest;
import org.mesik.review.dto.response.ReportResponse;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReportRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ReviewRepository reviewRepository;

    @Override
    @Transactional
    public Mono<ReportResponse> createReport(Long reviewId, Long reporterId, ReportCreateRequest request) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> {
                    if (review.getUserId().equals(reporterId)) {
                        return Mono.error(new BusinessException(ErrorCode.INVALID_REPORT_TARGET));
                    }

                    return reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
                                    reporterId, ReportTargetType.REVIEW, reviewId)
                            .flatMap(exists -> {
                                if (exists) {
                                    return Mono.error(new BusinessException(ErrorCode.DUPLICATE_REPORT));
                                }

                                Report report = Report.builder()
                                        .reporterId(reporterId)
                                        .targetType(ReportTargetType.REVIEW)
                                        .targetId(reviewId)
                                        .reason(request.reason())
                                        .description(request.description())
                                        .status(ReportStatus.PENDING)
                                        .createdAt(LocalDateTime.now())
                                        .build();

                                return reportRepository.save(report)
                                        .map(ReportResponse::from);
                            });
                });
    }
}
