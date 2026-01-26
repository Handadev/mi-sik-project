package org.mesik.restaurant.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Restaurant
    RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "레스토랑을 찾을 수 없습니다"),
    INVALID_COORDINATES(HttpStatus.BAD_REQUEST, "유효하지 않은 좌표입니다"),
    INVALID_SEARCH_PARAMETER(HttpStatus.BAD_REQUEST, "유효하지 않은 검색 조건입니다"),

    // Common
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "유효성 검사 실패"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류");

    private final HttpStatus status;
    private final String message;
}
