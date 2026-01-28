package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.domain.entity.Report;
import org.mesik.admin.domain.enums.ReportReason;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.repository.ReportRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(reportRepository);
    }

    @Nested
    @DisplayName("getReports")
    class GetReportsTest {

        @Test
        @DisplayName("신고 목록 조회 성공")
        void shouldGetReportsSuccessfully() {
            // given
            Report report1 = Report.builder()
                    .id(1L)
                    .reporterId(100L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            Report report2 = Report.builder()
                    .id(2L)
                    .reporterId(101L)
                    .targetType(ReportTargetType.RESTAURANT)
                    .targetId("rest-456")
                    .reason(ReportReason.FALSE_INFO)
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findAllByOrderByCreatedAtDesc(any()))
                    .thenReturn(Flux.just(report1, report2));
            when(reportRepository.countAll())
                    .thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(reportService.getReports(0, 20, null, null))
                    .expectNextMatches(response ->
                            response.reports().size() == 2 &&
                            response.reports().get(0).id().equals(1L))
                    .verifyComplete();
        }

        @Test
        @DisplayName("상태 필터로 신고 목록 조회")
        void shouldGetReportsWithStatusFilter() {
            // given
            Report report = Report.builder()
                    .id(1L)
                    .reporterId(100L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findByStatusOrderByCreatedAtDesc(eq(ReportStatus.PENDING), any()))
                    .thenReturn(Flux.just(report));
            when(reportRepository.countByStatus(ReportStatus.PENDING))
                    .thenReturn(Mono.just(1L));

            // when & then
            StepVerifier.create(reportService.getReports(0, 20, "PENDING", null))
                    .expectNextMatches(response ->
                            response.reports().size() == 1 &&
                            response.reports().get(0).status().equals("PENDING"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getReportById")
    class GetReportByIdTest {

        @Test
        @DisplayName("신고 상세 조회 성공")
        void shouldGetReportByIdSuccessfully() {
            // given
            long reportId = 1L;
            Report report = Report.builder()
                    .id(reportId)
                    .reporterId(100L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .description("스팸 내용입니다")
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findById(reportId))
                    .thenReturn(Mono.just(report));

            // when & then
            StepVerifier.create(reportService.getReportById(reportId))
                    .expectNextMatches(response ->
                            response.id().equals(reportId) &&
                            response.description().equals("스팸 내용입니다"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 신고 조회 시 에러")
        void shouldThrowErrorWhenReportNotFound() {
            // given
            long reportId = 999L;
            when(reportRepository.findById(reportId))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(reportService.getReportById(reportId))
                    .expectError(BusinessException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("processReport")
    class ProcessReportTest {

        @Test
        @DisplayName("신고 처리(RESOLVE) 성공")
        void shouldResolveReportSuccessfully() {
            // given
            long reportId = 1L;
            long adminId = 100L;
            Report report = Report.builder()
                    .id(reportId)
                    .reporterId(200L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findById(reportId))
                    .thenReturn(Mono.just(report));
            when(reportRepository.save(any(Report.class)))
                    .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            // when & then
            StepVerifier.create(reportService.processReport(reportId, "RESOLVE", "처리 완료", adminId))
                    .expectNextMatches(response ->
                            response.status().equals("RESOLVED") &&
                            response.processedBy().equals(adminId))
                    .verifyComplete();
        }

        @Test
        @DisplayName("신고 기각(REJECT) 성공")
        void shouldRejectReportSuccessfully() {
            // given
            long reportId = 1L;
            long adminId = 100L;
            Report report = Report.builder()
                    .id(reportId)
                    .reporterId(200L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .status(ReportStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findById(reportId))
                    .thenReturn(Mono.just(report));
            when(reportRepository.save(any(Report.class)))
                    .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            // when & then
            StepVerifier.create(reportService.processReport(reportId, "REJECT", "허위 신고", adminId))
                    .expectNextMatches(response ->
                            response.status().equals("REJECTED") &&
                            response.resolutionNote().equals("허위 신고"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("이미 처리된 신고 처리 시 에러")
        void shouldThrowErrorWhenAlreadyProcessed() {
            // given
            long reportId = 1L;
            long adminId = 100L;
            Report report = Report.builder()
                    .id(reportId)
                    .reporterId(200L)
                    .targetType(ReportTargetType.REVIEW)
                    .targetId("review-123")
                    .reason(ReportReason.SPAM)
                    .status(ReportStatus.RESOLVED) // 이미 처리됨
                    .createdAt(Instant.now())
                    .build();

            when(reportRepository.findById(reportId))
                    .thenReturn(Mono.just(report));

            // when & then
            StepVerifier.create(reportService.processReport(reportId, "RESOLVE", null, adminId))
                    .expectError(BusinessException.class)
                    .verify();
        }
    }
}
