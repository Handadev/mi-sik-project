package org.mesik.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.request.UserStatusChangeRequest;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.UserDetailResponse;
import org.mesik.admin.dto.response.UserListResponse;
import org.mesik.admin.service.UserManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class UserManagementController {

    private final UserManagementService userManagementService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<UserListResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        log.debug("사용자 목록 조회: page={}, size={}, status={}, search={}", page, size, status, search);

        return userManagementService.getUsers(page, size, status, search)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<UserDetailResponse>>> getUserById(@PathVariable Long id) {
        log.debug("사용자 상세 조회: id={}", id);

        return userManagementService.getUserById(id)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public Mono<ResponseEntity<ApiResponse<UserDetailResponse>>> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusChangeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("사용자 상태 변경 요청: userId={}, newStatus={}, admin={}",
                id, request.status(), userDetails != null ? userDetails.getUsername() : "unknown");

        // TODO: 실제 adminId를 가져오는 로직 필요
        long adminId = 1L; // 임시값

        return userManagementService.updateUserStatus(id, request.status(), request.reason(), adminId)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }
}
