package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.domain.Report;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReportReason;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.dto.request.ReportCreateRequest;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReportRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService 테스트")
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    private Review testReview;
    private Report testReport;
    private ReportCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        testReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.now())
                .likeCount(10)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        testReport = Report.builder()
                .id(1L)
                .reporterId(2L)
                .targetType(ReportTargetType.REVIEW)
                .targetId(1L)
                .reason(ReportReason.SPAM)
                .description("스팸 리뷰입니다")
                .status(ReportStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = new ReportCreateRequest(ReportReason.SPAM, "스팸 리뷰입니다");
    }

    @Test
    @DisplayName("신고를 생성할 수 있다")
    void shouldCreateReport() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(2L, ReportTargetType.REVIEW, 1L))
                .thenReturn(Mono.just(false));
        when(reportRepository.save(any(Report.class)))
                .thenReturn(Mono.just(testReport));

        // when & then
        StepVerifier.create(reportService.createReport(1L, 2L, createRequest))
                .expectNextMatches(response ->
                        response.id().equals(1L) &&
                                response.reporterId().equals(2L) &&
                                response.targetType() == ReportTargetType.REVIEW &&
                                response.targetId().equals(1L) &&
                                response.reason() == ReportReason.SPAM &&
                                response.status() == ReportStatus.PENDING
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("중복 신고 시 오류가 발생한다")
    void shouldThrowExceptionWhenDuplicateReport() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(2L, ReportTargetType.REVIEW, 1L))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(reportService.createReport(1L, 2L, createRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.DUPLICATE_REPORT
                )
                .verify();
    }

    @Test
    @DisplayName("존재하지 않는 리뷰 신고 시 오류가 발생한다")
    void shouldThrowExceptionWhenReviewNotFound() {
        // given
        when(reviewRepository.findById(anyLong()))
                .thenReturn(Mono.empty());

        // when & then
        StepVerifier.create(reportService.createReport(999L, 2L, createRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.REVIEW_NOT_FOUND
                )
                .verify();
    }

    @Test
    @DisplayName("자신의 리뷰를 신고하면 오류가 발생한다")
    void shouldThrowExceptionWhenReportOwnReview() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));

        // when & then (리뷰 작성자: userId=1, 신고자: reporterId=1)
        StepVerifier.create(reportService.createReport(1L, 1L, createRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.INVALID_REPORT_TARGET
                )
                .verify();
    }
}
