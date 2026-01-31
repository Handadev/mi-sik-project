package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.DeleteAccountRequest;
import org.mesik.user.dto.request.PasswordChangeRequest;
import org.mesik.user.dto.request.UserUpdateRequest;
import org.mesik.user.dto.response.UserResponse;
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
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final UserCacheService userCacheService;

    /**
     * 내 정보 조회 (캐시 우선)
     */
    public Mono<UserResponse> getMyProfile(Long userId) {
        return userCacheService.getCachedUserProfile(userId)
                .switchIfEmpty(Mono.defer(() ->
                        findActiveUserById(userId)
                                .map(UserResponse::from)
                                .flatMap(response -> userCacheService.cacheUserProfile(userId, response)
                                        .thenReturn(response))
                ));
    }

    /**
     * 내 정보 수정 (캐시 무효화 후 재캐싱)
     */
    public Mono<UserResponse> updateMyProfile(Long userId, UserUpdateRequest request) {
        return findActiveUserById(userId)
                .flatMap(user -> {
                    User.UserBuilder builder = user.toBuilder()
                            .updatedAt(LocalDateTime.now());

                    if (request.nickname() != null) {
                        builder.nickname(request.nickname());
                    }
                    if (request.profileImageUrl() != null) {
                        builder.profileImageUrl(request.profileImageUrl());
                    }

                    return userRepository.save(builder.build());
                })
                .map(UserResponse::from)
                .flatMap(response -> userCacheService.invalidateUserProfileCache(userId)
                        .then(userCacheService.cacheUserProfile(userId, response))
                        .thenReturn(response));
    }

    /**
     * 비밀번호 변경
     */
    public Mono<Void> changePassword(Long userId, PasswordChangeRequest request) {
        return findActiveUserById(userId)
                .flatMap(user -> {
                    // Google 전용 계정 (비밀번호 없음) 체크
                    if (user.getPassword() == null) {
                        return Mono.error(new BusinessException(ErrorCode.INVALID_PASSWORD, "소셜 로그인 계정은 비밀번호를 변경할 수 없습니다"));
                    }

                    // 현재 비밀번호 확인
                    if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
                        return Mono.error(new BusinessException(ErrorCode.INVALID_PASSWORD));
                    }

                    // 새 비밀번호 암호화 및 저장
                    User updatedUser = user.toBuilder()
                            .password(passwordEncoder.encode(request.newPassword()))
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return userRepository.save(updatedUser);
                })
                // 모든 Refresh Token 무효화 (보안)
                .flatMap(user -> refreshTokenService.deleteByUserId(user.getId()));
    }

    /**
     * 회원 탈퇴 (소프트 삭제, 캐시 삭제)
     */
    public Mono<Void> deleteAccount(Long userId, DeleteAccountRequest request) {
        return findActiveUserById(userId)
                .flatMap(user -> {
                    // LOCAL 계정은 비밀번호 확인 필수
                    if (user.getPassword() != null) {
                        String password = request.password();
                        if (password == null || password.isBlank()) {
                            return Mono.error(new BusinessException(ErrorCode.INVALID_PASSWORD, "비밀번호를 입력해주세요"));
                        }
                        if (!passwordEncoder.matches(password, user.getPassword())) {
                            return Mono.error(new BusinessException(ErrorCode.INVALID_PASSWORD));
                        }
                    }

                    // 소프트 삭제 (status = DELETED)
                    User deletedUser = user.toBuilder()
                            .status(UserStatus.DELETED)
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return userRepository.save(deletedUser);
                })
                // 모든 Refresh Token 무효화 및 캐시 삭제
                .flatMap(user -> Mono.when(
                        refreshTokenService.deleteByUserId(user.getId()),
                        userCacheService.invalidateUserProfileCache(user.getId())
                ));
    }

    /**
     * 활성 사용자 조회 (DELETED 상태 제외)
     */
    private Mono<User> findActiveUserById(Long userId) {
        return userRepository.findById(userId)
                .filter(user -> user.getStatus() != UserStatus.DELETED)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId)));
    }
}
