package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.TokenResponse;
import org.mesik.user.exception.DuplicateEmailException;
import org.mesik.user.exception.InvalidCredentialsException;
import org.mesik.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * 회원가입
     */
    public Mono<TokenResponse> signup(SignupRequest request) {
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
                .map(savedUser -> {
                    String accessToken = jwtService.generateAccessToken(savedUser);
                    return new TokenResponse(accessToken, jwtService.getAccessTokenExpiry());
                });
    }

    /**
     * 로그인
     */
    public Mono<TokenResponse> login(LoginRequest request) {
        return userRepository.findByEmail(request.email())
                .switchIfEmpty(Mono.error(new InvalidCredentialsException()))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                        return Mono.error(new InvalidCredentialsException());
                    }

                    String accessToken = jwtService.generateAccessToken(user);
                    return Mono.just(new TokenResponse(accessToken, jwtService.getAccessTokenExpiry()));
                });
    }
}
