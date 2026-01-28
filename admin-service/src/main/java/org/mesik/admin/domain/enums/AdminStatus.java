package org.mesik.admin.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdminStatus {

    ACTIVE("활성"),
    SUSPENDED("정지됨"),
    DELETED("삭제됨");

    private final String description;
}
