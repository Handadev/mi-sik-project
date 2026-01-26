package org.mesik.user.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = OAuthPropertiesTest.TestConfig.class)
@TestPropertySource(properties = {
        "oauth2.google.client-id=test-client-id",
        "oauth2.google.client-secret=test-client-secret",
        "oauth2.google.redirect-uri=http://localhost:3000/api/auth/callback/google"
})
@DisplayName("OAuthProperties 테스트")
class OAuthPropertiesTest {

    @EnableConfigurationProperties(OAuthProperties.class)
    static class TestConfig {
    }

    @Autowired
    private OAuthProperties oAuthProperties;

    @Test
    @DisplayName("Google OAuth 설정이 올바르게 바인딩된다")
    void should_bind_google_oauth_properties() {
        assertThat(oAuthProperties).isNotNull();

        OAuthProperties.GoogleOAuth google = oAuthProperties.getGoogle();
        assertThat(google).isNotNull();
        assertThat(google.getClientId()).isEqualTo("test-client-id");
        assertThat(google.getClientSecret()).isEqualTo("test-client-secret");
        assertThat(google.getRedirectUri()).isEqualTo("http://localhost:3000/api/auth/callback/google");
    }

    @Test
    @DisplayName("Google Authorization URL을 올바르게 생성한다")
    void should_generate_google_authorization_url() {
        String state = "random-state-123";
        String authUrl = oAuthProperties.getGoogle().buildAuthorizationUrl(state);

        assertThat(authUrl).contains("https://accounts.google.com/o/oauth2/v2/auth");
        assertThat(authUrl).contains("client_id=test-client-id");
        assertThat(authUrl).contains("redirect_uri=http%3A%2F%2Flocalhost%3A3000%2Fapi%2Fauth%2Fcallback%2Fgoogle");
        assertThat(authUrl).contains("response_type=code");
        assertThat(authUrl).contains("scope=openid+email+profile");
        assertThat(authUrl).contains("state=random-state-123");
    }

    @Test
    @DisplayName("Google Token Endpoint URL이 올바르게 설정된다")
    void should_have_correct_token_endpoint() {
        assertThat(oAuthProperties.getGoogle().getTokenUri())
                .isEqualTo("https://oauth2.googleapis.com/token");
    }

    @Test
    @DisplayName("Google UserInfo Endpoint URL이 올바르게 설정된다")
    void should_have_correct_userinfo_endpoint() {
        assertThat(oAuthProperties.getGoogle().getUserInfoUri())
                .isEqualTo("https://www.googleapis.com/oauth2/v3/userinfo");
    }
}
