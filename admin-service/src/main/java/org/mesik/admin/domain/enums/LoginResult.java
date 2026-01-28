package org.mesik.admin.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LoginResult {

    SUCCESS("로그인 성공"),
    FAIL_PASSWORD("비밀번호 실패"),
    FAIL_OTP("OTP 실패"),
    LOCKED("계정 잠금");

    private final String description;
}
