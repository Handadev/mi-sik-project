package org.mesik.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.domain.entity.RefreshToken;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 테스트")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthService authService;

    @Nested
    @DisplayName("회원가입 테스트")
    class SignupTest {

        private SignupRequest validRequest;

        @BeforeEach
        void setUp() {
            validRequest = new SignupRequest(
                    "test@example.com",
                    "Password1!",
                    "테스트유저"
            );
        }

        @Test
        @DisplayName("유효한 요청으로 회원가입에 성공한다")
        void should_signup_with_valid_request() {
            // given
            when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(false));
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                return Mono.just(User.builder()
                        .id(1L)
                        .email(user.getEmail())
                        .password(user.getPassword())
                        .nickname(user.getNickname())
                        .provider(user.getProvider())
                        .status(user.getStatus())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build());
            });
            when(jwtService.generateAccessToken(any(User.class)))
                    .thenReturn("access-token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(900L);
            when(refreshTokenService.createRefreshToken(any(User.class)))
                    .thenReturn(Mono.just(RefreshToken.builder()
                            .id(1L)
                            .userId(1L)
                            .token("refresh-token")
                            .expiresAt(LocalDateTime.now().plusDays(7))
                            .createdAt(LocalDateTime.now())
                            .build()));

            // when & then
            StepVerifier.create(authService.signup(validRequest))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("access-token");
                        assertThat(response.refreshToken().getToken()).isEqualTo("refresh-token");
                        assertThat(response.expiresIn()).isEqualTo(900L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("이미 존재하는 이메일로 회원가입 시 예외가 발생한다")
        void should_throw_exception_when_email_already_exists() {
            // given
            when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(authService.signup(validRequest))
                    .expectError(DuplicateEmailException.class)
                    .verify();
        }

        @Test
        @DisplayName("회원가입 시 비밀번호가 암호화되어 저장된다")
        void should_encode_password_when_signup() {
            // given
            when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(false));
            when(passwordEncoder.encode("Password1!")).thenReturn("bcryptEncodedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                assertThat(user.getPassword()).isEqualTo("bcryptEncodedPassword");
                return Mono.just(User.builder()
                        .id(1L)
                        .email(user.getEmail())
                        .password(user.getPassword())
                        .nickname(user.getNickname())
                        .provider(AuthProvider.LOCAL)
                        .status(UserStatus.ACTIVE)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build());
            });
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(900L);
            when(refreshTokenService.createRefreshToken(any(User.class)))
                    .thenReturn(Mono.just(RefreshToken.builder()
                            .id(1L)
                            .userId(1L)
                            .token("refresh-token")
                            .expiresAt(LocalDateTime.now().plusDays(7))
                            .build()));

            // when & then
            StepVerifier.create(authService.signup(validRequest))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("회원가입 시 provider는 LOCAL로 설정된다")
        void should_set_provider_as_local_when_signup() {
            // given
            when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(false));
            when(passwordEncoder.encode(anyString())).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                assertThat(user.getProvider()).isEqualTo(AuthProvider.LOCAL);
                return Mono.just(User.builder()
                        .id(1L)
                        .email(user.getEmail())
                        .password(user.getPassword())
                        .nickname(user.getNickname())
                        .provider(user.getProvider())
                        .status(UserStatus.ACTIVE)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build());
            });
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(900L);
            when(refreshTokenService.createRefreshToken(any(User.class)))
                    .thenReturn(Mono.just(RefreshToken.builder()
                            .id(1L)
                            .userId(1L)
                            .token("refresh-token")
                            .expiresAt(LocalDateTime.now().plusDays(7))
                            .build()));

            // when & then
            StepVerifier.create(authService.signup(validRequest))
                    .expectNextCount(1)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("로그인 테스트")
    class LoginTest {

        private LoginRequest validRequest;
        private User existingUser;

        @BeforeEach
        void setUp() {
            validRequest = new LoginRequest("test@example.com", "Password1!");
            existingUser = User.builder()
                    .id(1L)
                    .email("test@example.com")
                    .password("encodedPassword")
                    .nickname("테스트유저")
                    .provider(AuthProvider.LOCAL)
                    .status(UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
        }

        @Test
        @DisplayName("올바른 자격증명으로 로그인에 성공한다")
        void should_login_with_valid_credentials() {
            // given
            when(userRepository.findByEmail("test@example.com"))
                    .thenReturn(Mono.just(existingUser));
            when(passwordEncoder.matches("Password1!", "encodedPassword"))
                    .thenReturn(true);
            when(jwtService.generateAccessToken(any(User.class)))
                    .thenReturn("access-token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(900L);
            when(refreshTokenService.createRefreshToken(any(User.class)))
                    .thenReturn(Mono.just(RefreshToken.builder()
                            .id(1L)
                            .userId(1L)
                            .token("refresh-token")
                            .expiresAt(LocalDateTime.now().plusDays(7))
                            .build()));

            // when & then
            StepVerifier.create(authService.login(validRequest))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("access-token");
                        assertThat(response.refreshToken().getToken()).isEqualTo("refresh-token");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 이메일로 로그인 시 예외가 발생한다")
        void should_throw_exception_when_email_not_found() {
            // given
            when(userRepository.findByEmail(anyString()))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(authService.login(validRequest))
                    .expectError(InvalidCredentialsException.class)
                    .verify();
        }

        @Test
        @DisplayName("잘못된 비밀번호로 로그인 시 예외가 발생한다")
        void should_throw_exception_when_password_invalid() {
            // given
            when(userRepository.findByEmail("test@example.com"))
                    .thenReturn(Mono.just(existingUser));
            when(passwordEncoder.matches("Password1!", "encodedPassword"))
                    .thenReturn(false);

            // when & then
            StepVerifier.create(authService.login(validRequest))
                    .expectError(InvalidCredentialsException.class)
                    .verify();
        }

        @Test
        @DisplayName("비활성 상태 사용자 로그인 시 예외가 발생한다")
        void should_throw_exception_when_user_not_active() {
            // given
            User suspendedUser = User.builder()
                    .id(1L)
                    .email("test@example.com")
                    .password("encodedPassword")
                    .nickname("테스트유저")
                    .provider(AuthProvider.LOCAL)
                    .status(UserStatus.SUSPENDED)
                    .build();

            when(userRepository.findByEmail("test@example.com"))
                    .thenReturn(Mono.just(suspendedUser));
            when(passwordEncoder.matches("Password1!", "encodedPassword"))
                    .thenReturn(true);

            // when & then
            StepVerifier.create(authService.login(validRequest))
                    .expectError(UserNotActiveException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("토큰 갱신 테스트")
    class RefreshTokensTest {

        private User activeUser;
        private RefreshToken validRefreshToken;

        @BeforeEach
        void setUp() {
            activeUser = User.builder()
                    .id(1L)
                    .email("test@example.com")
                    .nickname("테스트유저")
                    .provider(AuthProvider.LOCAL)
                    .status(UserStatus.ACTIVE)
                    .build();

            validRefreshToken = RefreshToken.builder()
                    .id(1L)
                    .userId(1L)
                    .token("old-refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .build();
        }

        @Test
        @DisplayName("유효한 Refresh Token으로 토큰을 갱신한다")
        void should_refresh_tokens_with_valid_refresh_token() {
            // given
            RefreshToken newRefreshToken = RefreshToken.builder()
                    .id(2L)
                    .userId(1L)
                    .token("new-refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .build();

            when(refreshTokenService.rotateRefreshToken("old-refresh-token"))
                    .thenReturn(Mono.just(newRefreshToken));
            when(userRepository.findById(1L))
                    .thenReturn(Mono.just(activeUser));
            when(jwtService.generateAccessToken(any(User.class)))
                    .thenReturn("new-access-token");
            when(jwtService.getAccessTokenExpiry()).thenReturn(900L);

            // when & then
            StepVerifier.create(authService.refreshTokens("old-refresh-token"))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("new-access-token");
                        assertThat(response.refreshToken().getToken()).isEqualTo("new-refresh-token");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("비활성 사용자의 토큰 갱신 시 예외가 발생한다")
        void should_throw_exception_when_user_not_active_on_refresh() {
            // given
            User suspendedUser = User.builder()
                    .id(1L)
                    .email("test@example.com")
                    .status(UserStatus.SUSPENDED)
                    .build();

            RefreshToken newRefreshToken = RefreshToken.builder()
                    .id(2L)
                    .userId(1L)
                    .token("new-refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .build();

            when(refreshTokenService.rotateRefreshToken("old-refresh-token"))
                    .thenReturn(Mono.just(newRefreshToken));
            when(userRepository.findById(1L))
                    .thenReturn(Mono.just(suspendedUser));
            when(refreshTokenService.deleteByUserId(1L))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(authService.refreshTokens("old-refresh-token"))
                    .expectError(UserNotActiveException.class)
                    .verify();
        }

        @Test
        @DisplayName("존재하지 않는 사용자의 토큰 갱신 시 예외가 발생한다")
        void should_throw_exception_when_user_not_found_on_refresh() {
            // given
            RefreshToken newRefreshToken = RefreshToken.builder()
                    .id(2L)
                    .userId(999L)
                    .token("new-refresh-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .build();

            when(refreshTokenService.rotateRefreshToken("old-refresh-token"))
                    .thenReturn(Mono.just(newRefreshToken));
            when(userRepository.findById(999L))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(authService.refreshTokens("old-refresh-token"))
                    .expectError(InvalidTokenException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("로그아웃 테스트")
    class LogoutTest {

        @Test
        @DisplayName("Refresh Token으로 로그아웃에 성공한다")
        void should_logout_with_refresh_token() {
            // given
            when(refreshTokenService.deleteByToken("refresh-token"))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(authService.logout("refresh-token"))
                    .verifyComplete();

            verify(refreshTokenService).deleteByToken("refresh-token");
        }

        @Test
        @DisplayName("null 토큰으로 로그아웃해도 예외가 발생하지 않는다")
        void should_not_throw_exception_for_null_token() {
            // when & then
            StepVerifier.create(authService.logout(null))
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 토큰으로 로그아웃해도 예외가 발생하지 않는다")
        void should_not_throw_exception_for_empty_token() {
            // when & then
            StepVerifier.create(authService.logout(""))
                    .verifyComplete();
        }
    }
}
