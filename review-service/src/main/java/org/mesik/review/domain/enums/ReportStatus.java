package org.mesik.review.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReportStatus {

    PENDING("대기 중"),
    RESOLVED("처리 완료"),
    DISMISSED("기각");

    private final String description;
}
