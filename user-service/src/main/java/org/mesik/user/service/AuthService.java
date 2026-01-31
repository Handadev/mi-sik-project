package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.oauth.GoogleUserInfo;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.AuthResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtCacheService jwtCacheService;
    private final RefreshTokenService refreshTokenService;
    private final OAuthService oAuthService;

    /**
     * 회원가입
     */
    public Mono<AuthResponse> signup(SignupRequest request) {
        return userRepository.existsByEmail(request.email())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BusinessException(ErrorCode.DUPLICATE_EMAIL, "이미 사용 중인 이메일입니다: " + request.email()));
                    }

                    User user = User.builder()
                            .email(request.email())
                            .password(passwordEncoder.encode(request.password()))
                            .nickname(request.nickname())
                            .provider(AuthProvider.LOCAL)
                            .status(UserStatus.ACTIVE)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return userRepository.save(user);
                })
                .flatMap(this::generateAuthResponse);
    }

    /**
     * 로그인
     */
    public Mono<AuthResponse> login(LoginRequest request) {
        return userRepository.findByEmail(request.email())
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS)))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                        return Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS));
                    }

                    if (user.getStatus() != UserStatus.ACTIVE) {
                        return Mono.error(new BusinessException(ErrorCode.USER_NOT_ACTIVE));
                    }

                    return generateAuthResponse(user);
                });
    }

    /**
     * 토큰 갱신
     */
    public Mono<AuthResponse> refreshTokens(String refreshToken) {
        return refreshTokenService.rotateRefreshToken(refreshToken)
                .flatMap(newRefreshToken ->
                        userRepository.findById(newRefreshToken.getUserId())
                                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN, "사용자를 찾을 수 없습니다")))
                                .flatMap(user -> {
                                    if (user.getStatus() != UserStatus.ACTIVE) {
                                        return refreshTokenService.deleteByUserId(user.getId())
                                                .then(Mono.error(new BusinessException(ErrorCode.USER_NOT_ACTIVE)));
                                    }

                                    String accessToken = jwtService.generateAccessToken(user);
                                    return Mono.just(new AuthResponse(
                                            accessToken,
                                            newRefreshToken,
                                            jwtService.getAccessTokenExpiry()
                                    ));
                                })
                );
    }

    /**
     * 로그아웃
     */
    public Mono<Void> logout(String refreshToken) {
        return logout(refreshToken, null);
    }

    /**
     * 로그아웃 (Access Token 캐시 무효화 포함)
     *
     * @param refreshToken Refresh Token
     * @param accessToken  Access Token (null 가능)
     */
    public Mono<Void> logout(String refreshToken, String accessToken) {
        Mono<Void> deleteRefreshToken = (refreshToken == null || refreshToken.isBlank())
                ? Mono.empty()
                : refreshTokenService.deleteByToken(refreshToken);

        Mono<Boolean> invalidateJwtCache = (accessToken == null || accessToken.isBlank())
                ? Mono.just(false)
                : jwtCacheService.invalidateJwtCache(accessToken);

        return Mono.when(deleteRefreshToken, invalidateJwtCache);
    }

    /**
     * Google OAuth 처리
     * Authorization Code를 받아 Google 사용자 정보를 조회하고 JWT 발급
     */
    public Mono<AuthResponse> processGoogleOAuth(String code) {
        return oAuthService.exchangeCodeForToken(code)
                .flatMap(tokenResponse -> oAuthService.getGoogleUserInfo(tokenResponse.accessToken()))
                .flatMap(this::findOrCreateGoogleUser)
                .flatMap(user -> {
                    if (user.getStatus() != UserStatus.ACTIVE) {
                        return Mono.error(new BusinessException(ErrorCode.USER_NOT_ACTIVE));
                    }
                    return generateAuthResponse(user);
                });
    }

    /**
     * Google 사용자 조회 또는 생성
     * - 이미 등록된 사용자: 기존 사용자 반환 (계정 연동 처리)
     * - 신규 사용자: 자동 회원가입
     */
    private Mono<User> findOrCreateGoogleUser(GoogleUserInfo userInfo) {
        // 1. Google providerId로 기존 사용자 조회
        return userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, userInfo.sub())
                .switchIfEmpty(Mono.defer(() ->
                        // 2. GOOGLE 사용자가 없으면 LOCAL_GOOGLE 사용자 조회
                        userRepository.findByProviderAndProviderId(AuthProvider.LOCAL_GOOGLE, userInfo.sub())
                ))
                .switchIfEmpty(Mono.defer(() ->
                        // 3. providerId로 못찾으면 이메일로 기존 LOCAL 사용자 조회 후 연동
                        userRepository.findByEmail(userInfo.email())
                                .flatMap(existingUser -> linkGoogleAccount(existingUser, userInfo))
                ))
                .switchIfEmpty(Mono.defer(() ->
                        // 4. 완전 신규 사용자면 자동 회원가입
                        createGoogleUser(userInfo)
                ));
    }

    /**
     * 기존 LOCAL 사용자에 Google 계정 연동
     * LOCAL → LOCAL_GOOGLE 전환
     */
    private Mono<User> linkGoogleAccount(User existingUser, GoogleUserInfo userInfo) {
        log.info("Linking Google account to existing user: email={}", existingUser.getEmail());

        User updatedUser = User.builder()
                .id(existingUser.getId())
                .email(existingUser.getEmail())
                .password(existingUser.getPassword())
                .nickname(existingUser.getNickname())
                .profileImageUrl(userInfo.picture() != null ? userInfo.picture() : existingUser.getProfileImageUrl())
                .provider(AuthProvider.LOCAL_GOOGLE)
                .providerId(userInfo.sub())
                .status(existingUser.getStatus())
                .createdAt(existingUser.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        return userRepository.save(updatedUser);
    }

    /**
     * 신규 Google 사용자 생성
     */
    private Mono<User> createGoogleUser(GoogleUserInfo userInfo) {
        log.info("Creating new Google user: email={}", userInfo.email());

        String nickname = generateNicknameFromGoogle(userInfo);

        User newUser = User.builder()
                .email(userInfo.email())
                .password(null) // Google 전용 계정은 비밀번호 없음
                .nickname(nickname)
                .profileImageUrl(userInfo.picture())
                .provider(AuthProvider.GOOGLE)
                .providerId(userInfo.sub())
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return userRepository.save(newUser);
    }

    /**
     * Google 사용자 정보에서 닉네임 생성
     * 우선순위: Google 이름 > 이메일 앞부분
     */
    private String generateNicknameFromGoogle(GoogleUserInfo userInfo) {
        if (userInfo.name() != null && !userInfo.name().isBlank()) {
            return userInfo.name();
        }

        String email = userInfo.email();
        int atIndex = email.indexOf('@');
        return atIndex > 0 ? email.substring(0, atIndex) : email;
    }

    /**
     * AuthResponse 생성 (Access Token + Refresh Token)
     */
    private Mono<AuthResponse> generateAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        return refreshTokenService.createRefreshToken(user)
                .map(refreshToken -> new AuthResponse(
                        accessToken,
                        refreshToken,
                        jwtService.getAccessTokenExpiry()
                ));
    }
}
