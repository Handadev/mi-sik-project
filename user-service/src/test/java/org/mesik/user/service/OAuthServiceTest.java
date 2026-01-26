package org.mesik.user.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.*;
import org.mesik.user.config.OAuthProperties;
import org.mesik.user.dto.oauth.GoogleTokenResponse;
import org.mesik.user.dto.oauth.GoogleUserInfo;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OAuthService 테스트")
class OAuthServiceTest {

    private MockWebServer mockWebServer;
    private OAuthService oAuthService;
    private OAuthProperties oAuthProperties;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url("/").toString();

        oAuthProperties = new OAuthProperties();
        OAuthProperties.GoogleOAuth google = new OAuthProperties.GoogleOAuth();
        google.setClientId("test-client-id");
        google.setClientSecret("test-client-secret");
        google.setRedirectUri("http://localhost:3000/api/auth/callback/google");
        google.setTokenUri(baseUrl + "token");
        google.setUserInfoUri(baseUrl + "userinfo");
        oAuthProperties.setGoogle(google);

        WebClient webClient = WebClient.builder().build();
        oAuthService = new OAuthService(oAuthProperties, webClient);
        objectMapper = new ObjectMapper();
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    @DisplayName("Google Authorization URL을 생성한다")
    void should_generate_google_authorization_url() {
        String authUrl = oAuthService.getGoogleAuthorizationUrl();

        assertThat(authUrl).isNotNull();
        assertThat(authUrl).contains("client_id=test-client-id");
        assertThat(authUrl).contains("redirect_uri=");
        assertThat(authUrl).contains("response_type=code");
        assertThat(authUrl).contains("scope=");
        assertThat(authUrl).contains("state=");
    }

    @Test
    @DisplayName("Authorization Code로 Access Token을 교환한다")
    void should_exchange_code_for_token() throws Exception {
        // Given
        GoogleTokenResponse tokenResponse = new GoogleTokenResponse(
                "mock-access-token",
                "mock-refresh-token",
                "Bearer",
                3600,
                "openid email profile",
                "mock-id-token"
        );

        mockWebServer.enqueue(new MockResponse()
                .setBody(objectMapper.writeValueAsString(tokenResponse))
                .addHeader("Content-Type", "application/json"));

        // When & Then
        StepVerifier.create(oAuthService.exchangeCodeForToken("test-auth-code"))
                .assertNext(response -> {
                    assertThat(response.accessToken()).isEqualTo("mock-access-token");
                    assertThat(response.tokenType()).isEqualTo("Bearer");
                    assertThat(response.expiresIn()).isEqualTo(3600);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Access Token으로 Google 사용자 정보를 조회한다")
    void should_get_google_user_info() throws Exception {
        // Given
        GoogleUserInfo userInfo = new GoogleUserInfo(
                "123456789",
                "test@example.com",
                true,
                "Test User",
                "Test",
                "User",
                "https://example.com/profile.jpg",
                "ko"
        );

        mockWebServer.enqueue(new MockResponse()
                .setBody(objectMapper.writeValueAsString(userInfo))
                .addHeader("Content-Type", "application/json"));

        // When & Then
        StepVerifier.create(oAuthService.getGoogleUserInfo("mock-access-token"))
                .assertNext(response -> {
                    assertThat(response.sub()).isEqualTo("123456789");
                    assertThat(response.email()).isEqualTo("test@example.com");
                    assertThat(response.emailVerified()).isTrue();
                    assertThat(response.name()).isEqualTo("Test User");
                    assertThat(response.picture()).isEqualTo("https://example.com/profile.jpg");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("State 파라미터가 매번 다르게 생성된다")
    void should_generate_unique_state() {
        String url1 = oAuthService.getGoogleAuthorizationUrl();
        String url2 = oAuthService.getGoogleAuthorizationUrl();

        // State 파라미터 추출
        String state1 = extractStateFromUrl(url1);
        String state2 = extractStateFromUrl(url2);

        assertThat(state1).isNotEqualTo(state2);
    }

    private String extractStateFromUrl(String url) {
        String[] params = url.split("&");
        for (String param : params) {
            if (param.startsWith("state=") || param.contains("state=")) {
                return param.substring(param.indexOf("state=") + 6);
            }
        }
        return null;
    }
}
