package org.mesik.admin.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdminRole {

    SUPER_ADMIN("슈퍼 관리자"),
    ADMIN("일반 관리자"),
    VIEWER("조회 전용");

    private final String description;
}
