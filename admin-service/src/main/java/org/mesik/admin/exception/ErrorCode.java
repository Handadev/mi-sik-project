package org.mesik.admin.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Admin
    ADMIN_NOT_FOUND(HttpStatus.NOT_FOUND, "관리자를 찾을 수 없습니다"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다"),
    ADMIN_NOT_ACTIVE(HttpStatus.FORBIDDEN, "비활성화된 계정입니다"),
    ADMIN_SUSPENDED(HttpStatus.FORBIDDEN, "정지된 계정입니다"),
    ADMIN_LOCKED(HttpStatus.FORBIDDEN, "계정이 잠겼습니다. 잠시 후 다시 시도해주세요"),

    // Auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다"),
    SESSION_INACTIVE(HttpStatus.UNAUTHORIZED, "세션이 비활성 상태입니다. 다시 로그인해주세요"),

    // Email
    EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "이메일 인증이 필요합니다"),
    EMAIL_ALREADY_VERIFIED(HttpStatus.BAD_REQUEST, "이미 인증된 이메일입니다"),
    EMAIL_VERIFICATION_EXPIRED(HttpStatus.BAD_REQUEST, "이메일 인증 링크가 만료되었습니다"),
    EMAIL_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "이메일 발송에 실패했습니다"),

    // OTP
    OTP_NOT_ENABLED(HttpStatus.BAD_REQUEST, "OTP가 등록되지 않았습니다"),
    OTP_ALREADY_ENABLED(HttpStatus.BAD_REQUEST, "이미 OTP가 등록되어 있습니다"),
    INVALID_OTP_CODE(HttpStatus.UNAUTHORIZED, "잘못된 OTP 코드입니다"),
    OTP_REQUIRED(HttpStatus.FORBIDDEN, "OTP 인증이 필요합니다"),

    // Password
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "현재 비밀번호가 올바르지 않습니다"),

    // User Management
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다"),
    USER_STATUS_CHANGE_FAILED(HttpStatus.BAD_REQUEST, "사용자 상태 변경에 실패했습니다"),

    // Restaurant Management
    RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "레스토랑을 찾을 수 없습니다"),
    RESTAURANT_STATUS_CHANGE_FAILED(HttpStatus.BAD_REQUEST, "레스토랑 상태 변경에 실패했습니다"),

    // Review Management
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없습니다"),
    REVIEW_STATUS_CHANGE_FAILED(HttpStatus.BAD_REQUEST, "리뷰 상태 변경에 실패했습니다"),

    // Report Management
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "신고를 찾을 수 없습니다"),
    REPORT_ALREADY_PROCESSED(HttpStatus.BAD_REQUEST, "이미 처리된 신고입니다"),

    // gRPC
    GRPC_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "서비스에 연결할 수 없습니다"),

    // Internal
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");

    private final HttpStatus status;
    private final String message;
}
