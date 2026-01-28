package org.mesik.adminstatisticsagent.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // AI Query
    AI_QUERY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "AI 질의 처리에 실패했습니다"),
    AI_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "AI 서비스에 연결할 수 없습니다"),
    UNSUPPORTED_QUERY(HttpStatus.BAD_REQUEST, "지원하지 않는 질의입니다"),

    // Tool Execution
    TOOL_EXECUTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "통계 도구 실행에 실패했습니다"),
    TOOL_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 통계 도구를 찾을 수 없습니다"),
    TOOL_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "통계 도구 실행 시간이 초과되었습니다"),

    // Rate Limiting
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "요청 횟수가 초과되었습니다. 잠시 후 다시 시도해주세요"),

    // Query History
    QUERY_NOT_FOUND(HttpStatus.NOT_FOUND, "질의 기록을 찾을 수 없습니다"),

    // gRPC
    GRPC_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "데이터 서비스에 연결할 수 없습니다"),

    // Validation
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청입니다"),

    // Internal
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");

    private final HttpStatus status;
    private final String message;
}
