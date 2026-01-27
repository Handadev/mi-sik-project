package org.mesik.review.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Review
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없습니다"),
    UNAUTHORIZED_REVIEW_ACCESS(HttpStatus.FORBIDDEN, "리뷰에 대한 권한이 없습니다"),
    INVALID_REVIEW_DATA(HttpStatus.BAD_REQUEST, "유효하지 않은 리뷰 데이터입니다"),
    INVALID_RATING(HttpStatus.BAD_REQUEST, "평점은 1~5 사이여야 합니다"),
    DUPLICATE_REVIEW(HttpStatus.CONFLICT, "이미 리뷰를 작성하셨습니다"),

    // Report
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "신고를 찾을 수 없습니다"),
    DUPLICATE_REPORT(HttpStatus.CONFLICT, "이미 신고하셨습니다"),
    INVALID_REPORT_TARGET(HttpStatus.BAD_REQUEST, "유효하지 않은 신고 대상입니다"),

    // Like
    ALREADY_LIKED(HttpStatus.CONFLICT, "이미 좋아요를 누르셨습니다"),
    LIKE_NOT_FOUND(HttpStatus.NOT_FOUND, "좋아요 기록을 찾을 수 없습니다"),

    // Common
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "유효성 검사 실패"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류");

    private final HttpStatus status;
    private final String message;
}
