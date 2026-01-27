package org.mesik.review.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReportTargetType {

    REVIEW("리뷰 신고"),
    USER("사용자 신고");

    private final String description;
}
