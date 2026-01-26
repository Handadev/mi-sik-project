package org.mesik.user.domain.enums;

/**
 * 사용자 인증 제공자 타입
 */
public enum AuthProvider {
    LOCAL,           // 이메일 가입
    GOOGLE,          // Google OAuth 전용
    LOCAL_GOOGLE     // 이메일 가입 후 Google 연동
}
