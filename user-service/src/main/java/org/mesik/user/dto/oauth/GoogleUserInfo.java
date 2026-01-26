package org.mesik.user.dto.oauth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Google OAuth 사용자 정보 DTO
 * UserInfo 엔드포인트에서 반환되는 사용자 정보
 */
public record GoogleUserInfo(
        /**
         * Google 사용자 고유 ID (sub claim)
         */
        String sub,

        /**
         * 사용자 이메일
         */
        String email,

        /**
         * 이메일 인증 여부
         */
        @JsonProperty("email_verified")
        Boolean emailVerified,

        /**
         * 사용자 전체 이름
         */
        String name,

        /**
         * 이름 (First name)
         */
        @JsonProperty("given_name")
        String givenName,

        /**
         * 성 (Family name)
         */
        @JsonProperty("family_name")
        String familyName,

        /**
         * 프로필 이미지 URL
         */
        String picture,

        /**
         * 언어 설정
         */
        String locale
) {
}
