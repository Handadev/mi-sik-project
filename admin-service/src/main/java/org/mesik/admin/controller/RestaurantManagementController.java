package org.mesik.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.request.RestaurantStatusChangeRequest;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.RestaurantDetailResponse;
import org.mesik.admin.dto.response.RestaurantListResponse;
import org.mesik.admin.service.RestaurantManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/restaurants")
@RequiredArgsConstructor
public class RestaurantManagementController {

    private final RestaurantManagementService restaurantManagementService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<RestaurantListResponse>>> getRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String search
    ) {
        log.debug("레스토랑 목록 조회: page={}, size={}, status={}, province={}, search={}",
                page, size, status, province, search);

        return restaurantManagementService.getRestaurants(page, size, status, province, search)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<RestaurantDetailResponse>>> getRestaurantById(@PathVariable String id) {
        log.debug("레스토랑 상세 조회: id={}", id);

        return restaurantManagementService.getRestaurantById(id)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public Mono<ResponseEntity<ApiResponse<RestaurantDetailResponse>>> updateRestaurantStatus(
            @PathVariable String id,
            @Valid @RequestBody RestaurantStatusChangeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("레스토랑 상태 변경 요청: restaurantId={}, newStatus={}, admin={}",
                id, request.status(), userDetails != null ? userDetails.getUsername() : "unknown");

        // TODO: 실제 adminId를 가져오는 로직 필요
        long adminId = 1L; // 임시값

        return restaurantManagementService.updateRestaurantStatus(id, request.status(), request.reason(), adminId)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }
}
