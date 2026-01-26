package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.AuthResponse;
import org.mesik.user.exception.DuplicateEmailException;
import org.mesik.user.exception.InvalidCredentialsException;
import org.mesik.user.exception.InvalidTokenException;
import org.mesik.user.exception.UserNotActiveException;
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
    private final RefreshTokenService refreshTokenService;

    /**
     * 회원가입
     */
    public Mono<AuthResponse> signup(SignupRequest request) {
        return userRepository.existsByEmail(request.email())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateEmailException(request.email()));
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
                .switchIfEmpty(Mono.error(new InvalidCredentialsException()))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                        return Mono.error(new InvalidCredentialsException());
                    }

                    if (user.getStatus() != UserStatus.ACTIVE) {
                        return Mono.error(new UserNotActiveException());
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
                                .switchIfEmpty(Mono.error(new InvalidTokenException("사용자를 찾을 수 없습니다")))
                                .flatMap(user -> {
                                    if (user.getStatus() != UserStatus.ACTIVE) {
                                        return refreshTokenService.deleteByUserId(user.getId())
                                                .then(Mono.error(new UserNotActiveException()));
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
        if (refreshToken == null || refreshToken.isBlank()) {
            return Mono.empty();
        }
        return refreshTokenService.deleteByToken(refreshToken);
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
