package org.mesik.review.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReviewStatus {

    ACTIVE("공개"),
    HIDDEN("숨김"),
    DELETED("삭제");

    private final String description;
}
