package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.config.JwtProperties;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.entity.AdminRefreshToken;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.repository.AdminRefreshTokenRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminRefreshTokenService 테스트")
class AdminRefreshTokenServiceTest {

    @Mock
    private AdminRefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private AdminRefreshTokenService refreshTokenService;

    private Admin testAdmin;

    @BeforeEach
    void setUp() {
        testAdmin = Admin.builder()
                .id(1L)
                .email("admin@test.com")
                .build();
    }

    @Nested
    @DisplayName("createRefreshToken 메서드")
    class CreateRefreshTokenTest {

        @Test
        @DisplayName("Refresh Token을 성공적으로 생성한다")
        void should_create_refresh_token() {
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(1));
            when(refreshTokenRepository.deleteByAdminId(anyLong())).thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(AdminRefreshToken.class)))
                    .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            StepVerifier.create(refreshTokenService.createRefreshToken(testAdmin))
                    .assertNext(token -> {
                        assertThat(token).isNotNull();
                        assertThat(token.getAdminId()).isEqualTo(1L);
                        assertThat(token.getToken()).isNotBlank();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("validateRefreshToken 메서드")
    class ValidateRefreshTokenTest {

        @Test
        @DisplayName("유효한 토큰을 검증한다")
        void should_validate_valid_token() {
            AdminRefreshToken validToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("valid-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .lastActivityAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken("valid-token"))
                    .thenReturn(Mono.just(validToken));

            StepVerifier.create(refreshTokenService.validateRefreshToken("valid-token"))
                    .assertNext(token -> assertThat(token.getToken()).isEqualTo("valid-token"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 토큰은 예외를 발생시킨다")
        void should_throw_exception_for_non_existent_token() {
            when(refreshTokenRepository.findByToken("non-existent"))
                    .thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.validateRefreshToken("non-existent"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.INVALID_TOKEN)
                    .verify();
        }

        @Test
        @DisplayName("만료된 토큰은 예외를 발생시킨다")
        void should_throw_exception_for_expired_token() {
            AdminRefreshToken expiredToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("expired-token")
                    .expiresAt(LocalDateTime.now().minusMinutes(1))
                    .lastActivityAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken("expired-token"))
                    .thenReturn(Mono.just(expiredToken));
            when(refreshTokenRepository.deleteByToken("expired-token"))
                    .thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.validateRefreshToken("expired-token"))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.TOKEN_EXPIRED)
                    .verify();
        }
    }

    @Nested
    @DisplayName("checkInactivity 메서드")
    class CheckInactivityTest {

        @Test
        @DisplayName("비활성 상태인 토큰은 예외를 발생시킨다")
        void should_throw_exception_for_inactive_token() {
            when(jwtProperties.getInactivityTimeout()).thenReturn(Duration.ofMinutes(30));

            AdminRefreshToken inactiveToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("inactive-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .lastActivityAt(LocalDateTime.now().minusMinutes(31))
                    .build();

            when(refreshTokenRepository.deleteByToken("inactive-token"))
                    .thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.checkInactivity(inactiveToken))
                    .expectErrorMatches(ex ->
                            ex instanceof BusinessException &&
                            ((BusinessException) ex).getErrorCode() == ErrorCode.SESSION_INACTIVE)
                    .verify();
        }

        @Test
        @DisplayName("활성 상태인 토큰은 그대로 반환한다")
        void should_return_token_for_active_session() {
            when(jwtProperties.getInactivityTimeout()).thenReturn(Duration.ofMinutes(30));

            AdminRefreshToken activeToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("active-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .lastActivityAt(LocalDateTime.now().minusMinutes(10))
                    .build();

            StepVerifier.create(refreshTokenService.checkInactivity(activeToken))
                    .assertNext(token -> assertThat(token.getToken()).isEqualTo("active-token"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("rotateRefreshToken 메서드")
    class RotateRefreshTokenTest {

        @Test
        @DisplayName("토큰을 회전시킨다")
        void should_rotate_token() {
            when(jwtProperties.getInactivityTimeout()).thenReturn(Duration.ofMinutes(30));
            when(jwtProperties.getRefreshTokenExpiry()).thenReturn(Duration.ofDays(1));

            AdminRefreshToken oldToken = AdminRefreshToken.builder()
                    .id(1L)
                    .adminId(1L)
                    .token("old-token")
                    .expiresAt(LocalDateTime.now().plusDays(1))
                    .lastActivityAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken("old-token"))
                    .thenReturn(Mono.just(oldToken));
            when(refreshTokenRepository.deleteByToken("old-token"))
                    .thenReturn(Mono.empty());
            when(refreshTokenRepository.save(any(AdminRefreshToken.class)))
                    .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

            StepVerifier.create(refreshTokenService.rotateRefreshToken("old-token"))
                    .assertNext(token -> {
                        assertThat(token.getToken()).isNotEqualTo("old-token");
                        assertThat(token.getAdminId()).isEqualTo(1L);
                    })
                    .verifyComplete();
        }
    }
}
