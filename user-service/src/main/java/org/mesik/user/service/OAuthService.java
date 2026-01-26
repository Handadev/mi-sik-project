package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.config.OAuthProperties;
import org.mesik.user.dto.oauth.GoogleTokenResponse;
import org.mesik.user.dto.oauth.GoogleUserInfo;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * OAuth 인증 서비스
 * Google OAuth 인증 흐름을 처리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthService {

    private final OAuthProperties oAuthProperties;
    private final WebClient webClient;

    /**
     * Google Authorization URL 생성
     * CSRF 방지를 위한 state 파라미터를 포함
     *
     * @return Authorization URL
     */
    public String getGoogleAuthorizationUrl() {
        String state = generateState();
        return oAuthProperties.getGoogle().buildAuthorizationUrl(state);
    }

    /**
     * Authorization Code를 Access Token으로 교환
     *
     * @param code Google에서 받은 Authorization Code
     * @return Google Token 응답
     */
    public Mono<GoogleTokenResponse> exchangeCodeForToken(String code) {
        OAuthProperties.GoogleOAuth google = oAuthProperties.getGoogle();

        log.debug("Exchanging authorization code for token");

        return webClient.post()
                .uri(google.getTokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("code", code)
                        .with("client_id", google.getClientId())
                        .with("client_secret", google.getClientSecret())
                        .with("redirect_uri", google.getRedirectUri())
                        .with("grant_type", "authorization_code"))
                .retrieve()
                .bodyToMono(GoogleTokenResponse.class)
                .doOnSuccess(response -> log.debug("Successfully exchanged code for token"))
                .doOnError(error -> log.error("Failed to exchange code for token: {}", error.getMessage()));
    }

    /**
     * Access Token으로 Google 사용자 정보 조회
     *
     * @param accessToken Google Access Token
     * @return Google 사용자 정보
     */
    public Mono<GoogleUserInfo> getGoogleUserInfo(String accessToken) {
        log.debug("Fetching Google user info");

        return webClient.get()
                .uri(oAuthProperties.getGoogle().getUserInfoUri())
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .bodyToMono(GoogleUserInfo.class)
                .doOnSuccess(userInfo -> log.debug("Successfully fetched user info for email: {}", userInfo.email()))
                .doOnError(error -> log.error("Failed to fetch user info: {}", error.getMessage()));
    }

    /**
     * CSRF 방지를 위한 state 파라미터 생성
     */
    private String generateState() {
        return UUID.randomUUID().toString();
    }
}
