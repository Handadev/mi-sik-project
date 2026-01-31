package org.mesik.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.DeleteAccountRequest;
import org.mesik.user.dto.request.PasswordChangeRequest;
import org.mesik.user.dto.request.UserUpdateRequest;
import org.mesik.user.dto.response.UserResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.UserRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 테스트")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserCacheService userCacheService;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .nickname("테스트유저")
                .profileImageUrl("https://example.com/image.jpg")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("내 정보 조회 테스트")
    class GetMyProfileTest {

        @Test
        @DisplayName("캐시에 데이터가 있으면 캐시에서 반환한다")
        void should_return_from_cache_when_cached() {
            // given
            UserResponse cachedResponse = UserResponse.from(testUser);
            when(userCacheService.getCachedUserProfile(1L)).thenReturn(Mono.just(cachedResponse));

            // when & then
            StepVerifier.create(userService.getMyProfile(1L))
                    .assertNext(response -> {
                        assertThat(response.id()).isEqualTo(1L);
                        assertThat(response.email()).isEqualTo("test@example.com");
                    })
                    .verifyComplete();

            verify(userRepository, never()).findById(anyLong());
        }

        @Test
        @DisplayName("캐시 미스 시 DB에서 조회하고 캐싱한다")
        void should_fetch_from_db_and_cache_on_miss() {
            // given
            when(userCacheService.getCachedUserProfile(1L)).thenReturn(Mono.empty());
            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(userCacheService.cacheUserProfile(anyLong(), any(UserResponse.class))).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.getMyProfile(1L))
                    .assertNext(response -> {
                        assertThat(response.id()).isEqualTo(1L);
                        assertThat(response.email()).isEqualTo("test@example.com");
                        assertThat(response.nickname()).isEqualTo("테스트유저");
                        assertThat(response.provider()).isEqualTo(AuthProvider.LOCAL);
                    })
                    .verifyComplete();

            verify(userCacheService).cacheUserProfile(anyLong(), any(UserResponse.class));
        }

        @Test
        @DisplayName("존재하지 않는 사용자 ID로 조회 시 BusinessException 발생")
        void should_throw_exception_when_user_not_found() {
            // given
            when(userCacheService.getCachedUserProfile(999L)).thenReturn(Mono.empty());
            when(userRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.getMyProfile(999L))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.USER_NOT_FOUND)
                    .verify();
        }

        @Test
        @DisplayName("탈퇴한 사용자 조회 시 BusinessException 발생")
        void should_throw_exception_when_user_is_deleted() {
            // given
            User deletedUser = testUser.toBuilder()
                    .status(UserStatus.DELETED)
                    .build();
            when(userCacheService.getCachedUserProfile(1L)).thenReturn(Mono.empty());
            when(userRepository.findById(1L)).thenReturn(Mono.just(deletedUser));

            // when & then
            StepVerifier.create(userService.getMyProfile(1L))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.USER_NOT_FOUND)
                    .verify();
        }
    }

    @Nested
    @DisplayName("내 정보 수정 테스트")
    class UpdateMyProfileTest {

        @Test
        @DisplayName("닉네임과 프로필 이미지를 수정하고 캐시를 갱신한다")
        void should_update_nickname_and_profile_image() {
            // given
            UserUpdateRequest request = new UserUpdateRequest("새닉네임", "https://new-image.com/img.jpg");
            User updatedUser = testUser.toBuilder()
                    .nickname("새닉네임")
                    .profileImageUrl("https://new-image.com/img.jpg")
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(updatedUser));
            when(userCacheService.invalidateUserProfileCache(1L)).thenReturn(Mono.just(true));
            when(userCacheService.cacheUserProfile(anyLong(), any(UserResponse.class))).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.updateMyProfile(1L, request))
                    .assertNext(response -> {
                        assertThat(response.nickname()).isEqualTo("새닉네임");
                        assertThat(response.profileImageUrl()).isEqualTo("https://new-image.com/img.jpg");
                    })
                    .verifyComplete();

            verify(userCacheService).invalidateUserProfileCache(1L);
            verify(userCacheService).cacheUserProfile(anyLong(), any(UserResponse.class));
        }

        @Test
        @DisplayName("닉네임만 수정한다 (프로필 이미지 null)")
        void should_update_only_nickname_when_profile_image_is_null() {
            // given
            UserUpdateRequest request = new UserUpdateRequest("새닉네임", null);
            User updatedUser = testUser.toBuilder()
                    .nickname("새닉네임")
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(updatedUser));
            when(userCacheService.invalidateUserProfileCache(1L)).thenReturn(Mono.just(true));
            when(userCacheService.cacheUserProfile(anyLong(), any(UserResponse.class))).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.updateMyProfile(1L, request))
                    .assertNext(response -> {
                        assertThat(response.nickname()).isEqualTo("새닉네임");
                        assertThat(response.profileImageUrl()).isEqualTo("https://example.com/image.jpg");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 사용자 수정 시 BusinessException 발생")
        void should_throw_exception_when_user_not_found() {
            // given
            UserUpdateRequest request = new UserUpdateRequest("새닉네임", null);
            when(userRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.updateMyProfile(999L, request))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.USER_NOT_FOUND)
                    .verify();
        }
    }

    @Nested
    @DisplayName("비밀번호 변경 테스트")
    class ChangePasswordTest {

        @Test
        @DisplayName("올바른 현재 비밀번호로 비밀번호를 변경한다")
        void should_change_password_with_correct_current_password() {
            // given
            PasswordChangeRequest request = new PasswordChangeRequest("CurrentPass1!", "NewPass1!");
            User updatedUser = testUser.toBuilder()
                    .password("newEncodedPassword")
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(passwordEncoder.matches("CurrentPass1!", testUser.getPassword())).thenReturn(true);
            when(passwordEncoder.encode("NewPass1!")).thenReturn("newEncodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(updatedUser));
            when(refreshTokenService.deleteByUserId(1L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(userService.changePassword(1L, request))
                    .verifyComplete();

            verify(refreshTokenService).deleteByUserId(1L);
        }

        @Test
        @DisplayName("잘못된 현재 비밀번호로 변경 시 BusinessException 발생")
        void should_throw_exception_when_current_password_is_wrong() {
            // given
            PasswordChangeRequest request = new PasswordChangeRequest("WrongPass1!", "NewPass1!");

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(passwordEncoder.matches("WrongPass1!", testUser.getPassword())).thenReturn(false);

            // when & then
            StepVerifier.create(userService.changePassword(1L, request))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_PASSWORD)
                    .verify();

            verify(refreshTokenService, never()).deleteByUserId(anyLong());
        }

        @Test
        @DisplayName("Google 전용 계정(비밀번호 없음)은 비밀번호 변경 불가")
        void should_throw_exception_when_google_only_user() {
            // given
            User googleUser = testUser.toBuilder()
                    .password(null)
                    .provider(AuthProvider.GOOGLE)
                    .build();
            PasswordChangeRequest request = new PasswordChangeRequest("CurrentPass1!", "NewPass1!");

            when(userRepository.findById(1L)).thenReturn(Mono.just(googleUser));

            // when & then
            StepVerifier.create(userService.changePassword(1L, request))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_PASSWORD)
                    .verify();
        }
    }

    @Nested
    @DisplayName("회원 탈퇴 테스트")
    class DeleteAccountTest {

        @Test
        @DisplayName("올바른 비밀번호로 회원 탈퇴 성공 및 캐시 삭제")
        void should_delete_account_with_correct_password() {
            // given
            DeleteAccountRequest request = new DeleteAccountRequest("Password1!");
            User deletedUser = testUser.toBuilder()
                    .status(UserStatus.DELETED)
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(passwordEncoder.matches("Password1!", testUser.getPassword())).thenReturn(true);
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(deletedUser));
            when(refreshTokenService.deleteByUserId(1L)).thenReturn(Mono.empty());
            when(userCacheService.invalidateUserProfileCache(1L)).thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(userService.deleteAccount(1L, request))
                    .verifyComplete();

            verify(refreshTokenService).deleteByUserId(1L);
            verify(userCacheService).invalidateUserProfileCache(1L);
        }

        @Test
        @DisplayName("잘못된 비밀번호로 탈퇴 시 BusinessException 발생")
        void should_throw_exception_when_password_is_wrong() {
            // given
            DeleteAccountRequest request = new DeleteAccountRequest("WrongPass1!");

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(passwordEncoder.matches("WrongPass1!", testUser.getPassword())).thenReturn(false);

            // when & then
            StepVerifier.create(userService.deleteAccount(1L, request))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_PASSWORD)
                    .verify();

            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Google 전용 계정은 비밀번호 없이 탈퇴 가능")
        void should_delete_google_only_account_without_password() {
            // given
            User googleUser = testUser.toBuilder()
                    .password(null)
                    .provider(AuthProvider.GOOGLE)
                    .build();
            DeleteAccountRequest request = new DeleteAccountRequest(null);
            User deletedUser = googleUser.toBuilder()
                    .status(UserStatus.DELETED)
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(googleUser));
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(deletedUser));
            when(refreshTokenService.deleteByUserId(1L)).thenReturn(Mono.empty());
            when(userCacheService.invalidateUserProfileCache(1L)).thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(userService.deleteAccount(1L, request))
                    .verifyComplete();
        }
    }
}
