package org.mesik.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.dto.response.TokenResponse;
import org.mesik.user.dto.response.UserResponse;
import org.mesik.user.exception.DuplicateEmailException;
import org.mesik.user.exception.InvalidCredentialsException;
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
import static org.mockito.ArgumentMatchers.anyString;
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

            // when & then
            StepVerifier.create(authService.signup(validRequest))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("access-token");
                        assertThat(response.tokenType()).isEqualTo("Bearer");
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

            // when & then
            StepVerifier.create(authService.login(validRequest))
                    .assertNext(response -> {
                        assertThat(response.accessToken()).isEqualTo("access-token");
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
    }
}
