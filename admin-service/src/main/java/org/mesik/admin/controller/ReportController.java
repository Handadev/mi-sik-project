package org.mesik.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.request.ReportProcessRequest;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.ReportDetailResponse;
import org.mesik.admin.dto.response.ReportListResponse;
import org.mesik.admin.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<ReportListResponse>>> getReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String targetType
    ) {
        log.debug("신고 목록 조회: page={}, size={}, status={}, targetType={}", page, size, status, targetType);

        return reportService.getReports(page, size, status, targetType)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<ReportDetailResponse>>> getReportById(@PathVariable Long id) {
        log.debug("신고 상세 조회: id={}", id);

        return reportService.getReportById(id)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public Mono<ResponseEntity<ApiResponse<ReportDetailResponse>>> processReport(
            @PathVariable Long id,
            @Valid @RequestBody ReportProcessRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("신고 처리 요청: reportId={}, action={}, admin={}",
                id, request.action(), userDetails != null ? userDetails.getUsername() : "unknown");

        // TODO: 실제 adminId를 가져오는 로직 필요
        long adminId = 1L; // 임시값

        return reportService.processReport(id, request.action(), request.resolutionNote(), adminId)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }
}
