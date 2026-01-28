package org.mesik.admin.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.entity.Report;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.domain.enums.ReportReason;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.mesik.admin.dto.request.ReportProcessRequest;
import org.mesik.admin.grpc.UserServiceGrpcClient;
import org.mesik.admin.grpc.RestaurantServiceGrpcClient;
import org.mesik.admin.grpc.ReviewServiceGrpcClient;
import org.mesik.admin.repository.AdminRepository;
import org.mesik.admin.repository.ReportRepository;
import org.mesik.admin.service.AdminJwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 관리 기능 통합 테스트
 * Testcontainers MariaDB를 사용하여 신고 처리 API 테스트
 * 사용자/레스토랑/리뷰 관리 API는 gRPC 의존성으로 인해 별도 처리
 */
@DisplayName("관리 기능 통합 테스트")
class AdminManagementIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdminJwtService adminJwtService;

    // gRPC 클라이언트들은 Mock 처리 (외부 서비스 의존)
    @MockitoBean
    private UserServiceGrpcClient userServiceGrpcClient;

    @MockitoBean
    private RestaurantServiceGrpcClient restaurantServiceGrpcClient;

    @MockitoBean
    private ReviewServiceGrpcClient reviewServiceGrpcClient;

    private static final String REPORTS_BASE_URL = "/api/v1/admin/reports";

    private Admin testAdmin;
    private String accessToken;

    @BeforeEach
    void setUp() {
        // 테스트용 관리자 생성
        testAdmin = createActiveAdmin("admin@test.com", "테스트관리자");
        accessToken = adminJwtService.generateAccessToken(testAdmin);
    }

    @Nested
    @DisplayName("신고 목록 조회 API")
    class GetReportsTest {

        @Test
        @DisplayName("신고 목록을 조회한다")
        @WithMockUser(roles = "ADMIN")
        void getReports_success() {
            // given
            createReport(1L, ReportTargetType.REVIEW, "1", ReportReason.SPAM, "스팸 신고");
            createReport(2L, ReportTargetType.RESTAURANT, "2", ReportReason.FALSE_INFO, "허위 정보");

            // when & then
            webTestClient.get()
                    .uri(REPORTS_BASE_URL + "?page=0&size=10")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.reports").isArray()
                    .jsonPath("$.data.pageInfo.totalElements").isNumber();
        }

        @Test
        @DisplayName("상태별로 신고를 필터링한다")
        @WithMockUser(roles = "ADMIN")
        void getReports_filterByStatus() {
            // given
            createReport(1L, ReportTargetType.REVIEW, "1", ReportReason.SPAM, "스팸");
            Report resolvedReport = createReport(2L, ReportTargetType.REVIEW, "2", ReportReason.SPAM, "처리됨");
            resolvedReport.resolve(testAdmin.getId(), "처리 완료");
            reportRepository.save(resolvedReport).block();

            // when & then
            webTestClient.get()
                    .uri(REPORTS_BASE_URL + "?status=PENDING")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.reports").isArray();
        }

        @Test
        @DisplayName("대상 유형별로 신고를 필터링한다")
        @WithMockUser(roles = "ADMIN")
        void getReports_filterByTargetType() {
            // given
            createReport(1L, ReportTargetType.REVIEW, "1", ReportReason.SPAM, "리뷰 신고");
            createReport(2L, ReportTargetType.RESTAURANT, "2", ReportReason.FALSE_INFO, "식당 신고");

            // when & then
            webTestClient.get()
                    .uri(REPORTS_BASE_URL + "?targetType=REVIEW")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.reports").isArray();
        }
    }

    @Nested
    @DisplayName("신고 상세 조회 API")
    class GetReportByIdTest {

        @Test
        @DisplayName("신고 상세를 조회한다")
        @WithMockUser(roles = "ADMIN")
        void getReportById_success() {
            // given
            Report report = createReport(1L, ReportTargetType.REVIEW, "review-123", ReportReason.SPAM, "상세 설명");

            // when & then
            webTestClient.get()
                    .uri(REPORTS_BASE_URL + "/" + report.getId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.id").isEqualTo(report.getId().intValue())
                    .jsonPath("$.data.targetType").isEqualTo("REVIEW")
                    .jsonPath("$.data.reason").isEqualTo("SPAM")
                    .jsonPath("$.data.status").isEqualTo("PENDING");
        }

        @Test
        @DisplayName("존재하지 않는 신고 조회 시 404를 반환한다")
        @WithMockUser(roles = "ADMIN")
        void getReportById_notFound() {
            // when & then
            webTestClient.get()
                    .uri(REPORTS_BASE_URL + "/99999")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    @Nested
    @DisplayName("신고 처리 API")
    class ProcessReportTest {

        @Test
        @DisplayName("신고를 승인 처리한다")
        @WithMockUser(roles = "ADMIN")
        void processReport_resolve_success() {
            // given
            Report report = createReport(1L, ReportTargetType.REVIEW, "review-123", ReportReason.SPAM, "스팸 리뷰");
            ReportProcessRequest request = new ReportProcessRequest("RESOLVE", "신고가 접수되어 처리되었습니다.");

            // when & then
            webTestClient.put()
                    .uri(REPORTS_BASE_URL + "/" + report.getId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.status").isEqualTo("RESOLVED")
                    .jsonPath("$.data.resolutionNote").isEqualTo("신고가 접수되어 처리되었습니다.");

            // DB에서 확인
            Report processedReport = reportRepository.findById(report.getId()).block();
            assertThat(processedReport.getStatus()).isEqualTo(ReportStatus.RESOLVED);
            assertThat(processedReport.getProcessedBy()).isNotNull();
            assertThat(processedReport.getProcessedAt()).isNotNull();
        }

        @Test
        @DisplayName("신고를 기각 처리한다")
        @WithMockUser(roles = "ADMIN")
        void processReport_reject_success() {
            // given
            Report report = createReport(1L, ReportTargetType.RESTAURANT, "rest-456", ReportReason.FALSE_INFO, "허위 정보");
            ReportProcessRequest request = new ReportProcessRequest("REJECT", "신고 내용이 사실과 다릅니다.");

            // when & then
            webTestClient.put()
                    .uri(REPORTS_BASE_URL + "/" + report.getId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.status").isEqualTo("REJECTED");

            // DB에서 확인
            Report processedReport = reportRepository.findById(report.getId()).block();
            assertThat(processedReport.getStatus()).isEqualTo(ReportStatus.REJECTED);
        }

        @Test
        @DisplayName("잘못된 액션으로 처리 시 400을 반환한다")
        @WithMockUser(roles = "ADMIN")
        void processReport_invalidAction_fails() {
            // given
            Report report = createReport(1L, ReportTargetType.REVIEW, "review-123", ReportReason.SPAM, "스팸");
            String invalidRequest = "{\"action\": \"INVALID\", \"resolutionNote\": \"테스트\"}";

            // when & then
            webTestClient.put()
                    .uri(REPORTS_BASE_URL + "/" + report.getId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(invalidRequest)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("이미 처리된 신고는 다시 처리할 수 없다")
        @WithMockUser(roles = "ADMIN")
        void processReport_alreadyProcessed_fails() {
            // given
            Report report = createReport(1L, ReportTargetType.REVIEW, "review-123", ReportReason.SPAM, "스팸");
            report.resolve(testAdmin.getId(), "이미 처리됨");
            reportRepository.save(report).block();

            ReportProcessRequest request = new ReportProcessRequest("RESOLVE", "다시 처리 시도");

            // when & then
            webTestClient.put()
                    .uri(REPORTS_BASE_URL + "/" + report.getId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }
    }

    // Helper methods

    private Admin createActiveAdmin(String email, String name) {
        Admin admin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .name(name)
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .emailVerified(true)
                .otpEnabled(true)
                .otpSecret("TESTSECRET")
                .loginFailCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return adminRepository.save(admin).block();
    }

    private Report createReport(Long reporterId, ReportTargetType targetType,
                                String targetId, ReportReason reason, String description) {
        Report report = Report.builder()
                .reporterId(reporterId)
                .targetType(targetType)
                .targetId(targetId)
                .reason(reason)
                .description(description)
                .status(ReportStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return reportRepository.save(report).block();
    }
}
