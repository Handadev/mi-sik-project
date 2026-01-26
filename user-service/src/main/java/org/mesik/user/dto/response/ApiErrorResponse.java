package org.mesik.user.dto.response;

import java.time.LocalDateTime;

/**
 * API 에러 응답 DTO
 */
public record ApiErrorResponse(
        boolean success,
        String code,
        String message,
        LocalDateTime timestamp
) {
    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(false, code, message, LocalDateTime.now());
    }
}
