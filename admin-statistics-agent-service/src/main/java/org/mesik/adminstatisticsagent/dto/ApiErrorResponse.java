package org.mesik.adminstatisticsagent.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiErrorResponse {

    private final String code;
    private final String message;

    public static ApiErrorResponse of(String code, String message) {
        return ApiErrorResponse.builder()
                .code(code)
                .message(message)
                .build();
    }
}
