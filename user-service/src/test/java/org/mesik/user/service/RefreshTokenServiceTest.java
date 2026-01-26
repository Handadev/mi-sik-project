package org.mesik.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.config.JwtProperties;
import org.mesik.user.domain.entity.RefreshToken;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.RefreshTokenRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenService 테스트")
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("테스트유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Refresh Token 생성 테스트")
    class CreateRefreshTokenTest {

        @Test
        @DisplayName("사용자에 대한 Refresh Token을 생성한다")
        void should_create_refresh_token_for_user() {
            // given
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(7));
            when(refreshTokenRepository.deleteByUserId(anyLong())).thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> {
                RefreshToken token = invocation.getArgument(0);
                return Mono.just(RefreshToken.builder()
                        .id(1L)
                        .userId(token.getUserId())
                        .token(token.getToken())
                        .expiresAt(token.getExpiresAt())
                        .createdAt(LocalDateTime.now())
                        .build());
            });

            // when & then
            StepVerifier.create(refreshTokenService.createRefreshToken(testUser))
                    .assertNext(token -> {
                        assertThat(token).isNotNull();
                        assertThat(token.getUserId()).isEqualTo(1L);
                        assertThat(token.getToken()).isNotBlank();
                        assertThat(token.getExpiresAt()).isAfter(LocalDateTime.now());
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("기존 Refresh Token을 삭제하고 새 토큰을 생성한다 (단일 디바이스 정책)")
        void should_delete_existing_tokens_before_creating_new_one() {
            // given
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(7));
            when(refreshTokenRepository.deleteByUserId(1L)).thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation ->
                    Mono.just(invocation.getArgument(0)));

            // when
            StepVerifier.create(refreshTokenService.createRefreshToken(testUser))
                    .expectNextCount(1)
                    .verifyComplete();

            // then
            verify(refreshTokenRepository).deleteByUserId(1L);
        }

        @Test
        @DisplayName("Refresh Token 형식이 UUID이다")
        void should_generate_uuid_format_token() {
            // given
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(7));
            when(refreshTokenRepository.deleteByUserId(anyLong())).thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation ->
                    Mono.just(invocation.getArgument(0)));

            // when & then
            StepVerifier.create(refreshTokenService.createRefreshToken(testUser))
                    .assertNext(token -> {
                        // UUID 형식 검증 (36자리, 8-4-4-4-12 형식)
                        assertThat(token.getToken()).matches(
                                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
                        );
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("Refresh Token 만료 시간이 7일로 설정된다")
        void should_set_expiry_to_7_days() {
            // given
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(7));
            when(refreshTokenRepository.deleteByUserId(anyLong())).thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation ->
                    Mono.just(invocation.getArgument(0)));

            // when & then
            StepVerifier.create(refreshTokenService.createRefreshToken(testUser))
                    .assertNext(token -> {
                        LocalDateTime expectedExpiry = LocalDateTime.now().plusDays(7);
                        // 1분 오차 허용
                        assertThat(token.getExpiresAt()).isBetween(
                                expectedExpiry.minusMinutes(1),
                                expectedExpiry.plusMinutes(1)
                        );
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Refresh Token 검증 테스트")
    class ValidateRefreshTokenTest {

        @Test
        @DisplayName("유효한 Refresh Token 검증에 성공한다")
        void should_validate_valid_refresh_token() {
            // given
            RefreshToken validToken = RefreshToken.builder()
                    .id(1L)
                    .userId(1L)
                    .token("valid-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .createdAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken("valid-token"))
                    .thenReturn(Mono.just(validToken));

            // when & then
            StepVerifier.create(refreshTokenService.validateRefreshToken("valid-token"))
                    .assertNext(token -> {
                        assertThat(token.getToken()).isEqualTo("valid-token");
                        assertThat(token.getUserId()).isEqualTo(1L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 Refresh Token 검증 시 예외가 발생한다")
        void should_throw_exception_for_nonexistent_token() {
            // given
            when(refreshTokenRepository.findByToken(anyString()))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.validateRefreshToken("nonexistent-token"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_TOKEN)
                    .verify();
        }

        @Test
        @DisplayName("만료된 Refresh Token 검증 시 예외가 발생하고 토큰이 삭제된다")
        void should_throw_exception_and_delete_expired_token() {
            // given
            RefreshToken expiredToken = RefreshToken.builder()
                    .id(1L)
                    .userId(1L)
                    .token("expired-token")
                    .expiresAt(LocalDateTime.now().minusDays(1))
                    .createdAt(LocalDateTime.now().minusDays(8))
                    .build();

            when(refreshTokenRepository.findByToken("expired-token"))
                    .thenReturn(Mono.just(expiredToken));
            when(refreshTokenRepository.deleteByToken("expired-token"))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.validateRefreshToken("expired-token"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.TOKEN_EXPIRED)
                    .verify();

            verify(refreshTokenRepository).deleteByToken("expired-token");
        }

        @Test
        @DisplayName("null 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_null_token() {
            StepVerifier.create(refreshTokenService.validateRefreshToken(null))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_TOKEN)
                    .verify();
        }

        @Test
        @DisplayName("빈 토큰 검증 시 예외가 발생한다")
        void should_throw_exception_for_empty_token() {
            StepVerifier.create(refreshTokenService.validateRefreshToken(""))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_TOKEN)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Token Rotation 테스트")
    class RotateRefreshTokenTest {

        @Test
        @DisplayName("기존 토큰을 삭제하고 새 토큰을 발급한다")
        void should_rotate_token() {
            // given
            RefreshToken oldToken = RefreshToken.builder()
                    .id(1L)
                    .userId(1L)
                    .token("old-token")
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .createdAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken("old-token"))
                    .thenReturn(Mono.just(oldToken));
            when(refreshTokenRepository.deleteByToken("old-token"))
                    .thenReturn(Mono.empty());
            when(jwtProperties.getRefreshTokenExpiry())
                    .thenReturn(Duration.ofDays(7));
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            // when & then
            StepVerifier.create(refreshTokenService.rotateRefreshToken("old-token"))
                    .assertNext(newToken -> {
                        assertThat(newToken.getToken()).isNotEqualTo("old-token");
                        assertThat(newToken.getUserId()).isEqualTo(1L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 토큰으로 rotation 시 예외가 발생한다")
        void should_throw_exception_for_nonexistent_token_rotation() {
            // given
            when(refreshTokenRepository.findByToken("nonexistent"))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.rotateRefreshToken("nonexistent"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_TOKEN)
                    .verify();
        }

        @Test
        @DisplayName("만료된 토큰으로 rotation 시 예외가 발생한다")
        void should_throw_exception_for_expired_token_rotation() {
            // given
            RefreshToken expiredToken = RefreshToken.builder()
                    .id(1L)
                    .userId(1L)
                    .token("expired-token")
                    .expiresAt(LocalDateTime.now().minusDays(1))
                    .createdAt(LocalDateTime.now().minusDays(8))
                    .build();

            when(refreshTokenRepository.findByToken("expired-token"))
                    .thenReturn(Mono.just(expiredToken));
            when(refreshTokenRepository.deleteByToken("expired-token"))
                    .thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.rotateRefreshToken("expired-token"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.TOKEN_EXPIRED)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Refresh Token 삭제 테스트")
    class DeleteRefreshTokenTest {

        @Test
        @DisplayName("사용자 ID로 모든 Refresh Token을 삭제한다")
        void should_delete_all_tokens_by_user_id() {
            // given
            when(refreshTokenRepository.deleteByUserId(1L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.deleteByUserId(1L))
                    .verifyComplete();

            verify(refreshTokenRepository).deleteByUserId(1L);
        }

        @Test
        @DisplayName("토큰 문자열로 Refresh Token을 삭제한다")
        void should_delete_token_by_token_string() {
            // given
            when(refreshTokenRepository.deleteByToken("token-to-delete")).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(refreshTokenService.deleteByToken("token-to-delete"))
                    .verifyComplete();

            verify(refreshTokenRepository).deleteByToken("token-to-delete");
        }
    }
}
