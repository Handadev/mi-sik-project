package org.mesik.user.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * OAuth2 설정 프로퍼티
 * application.yml의 oauth2.* 설정을 바인딩
 */
@Component
@ConfigurationProperties(prefix = "oauth2")
@Getter
@Setter
public class OAuthProperties {

    /**
     * Google OAuth 설정
     */
    private GoogleOAuth google = new GoogleOAuth();

    /**
     * Google OAuth 설정 클래스
     */
    @Getter
    @Setter
    public static class GoogleOAuth {

        /**
         * Google OAuth 클라이언트 ID
         */
        private String clientId;

        /**
         * Google OAuth 클라이언트 시크릿
         */
        private String clientSecret;

        /**
         * OAuth 콜백 리다이렉트 URI
         */
        private String redirectUri;

        /**
         * Google OAuth Authorization 엔드포인트
         */
        private String authorizationUri = "https://accounts.google.com/o/oauth2/v2/auth";

        /**
         * Google OAuth Token 엔드포인트
         */
        private String tokenUri = "https://oauth2.googleapis.com/token";

        /**
         * Google UserInfo 엔드포인트
         */
        private String userInfoUri = "https://www.googleapis.com/oauth2/v3/userinfo";

        /**
         * OAuth 스코프 (openid, email, profile)
         */
        private String scope = "openid email profile";

        /**
         * Google Authorization URL 생성
         *
         * @param state CSRF 방지를 위한 state 파라미터
         * @return Authorization URL
         */
        public String buildAuthorizationUrl(String state) {
            return authorizationUri +
                    "?client_id=" + urlEncode(clientId) +
                    "&redirect_uri=" + urlEncode(redirectUri) +
                    "&response_type=code" +
                    "&scope=" + urlEncode(scope) +
                    "&state=" + urlEncode(state) +
                    "&access_type=offline" +
                    "&prompt=consent";
        }

        private String urlEncode(String value) {
            return URLEncoder.encode(value, StandardCharsets.UTF_8);
        }
    }
}
