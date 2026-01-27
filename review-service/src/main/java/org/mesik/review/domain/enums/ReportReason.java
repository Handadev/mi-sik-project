package org.mesik.review.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReportReason {

    SPAM("스팸/광고"),
    INAPPROPRIATE("부적절한 내용"),
    FALSE_INFO("허위 정보"),
    OTHER("기타");

    private final String description;
}
