package org.mesik.user.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.repository.RefreshTokenRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("ExpiredTokenCleanupScheduler 테스트")
@ExtendWith(MockitoExtension.class)
class ExpiredTokenCleanupSchedulerTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private ExpiredTokenCleanupScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new ExpiredTokenCleanupScheduler(refreshTokenRepository);
    }

    @Nested
    @DisplayName("만료 토큰 정리 테스트")
    class CleanupExpiredTokensTest {

        @Test
        @DisplayName("만료된 토큰을 삭제한다")
        void deletesExpiredTokens() {
            // given
            when(refreshTokenRepository.deleteByExpiresAtBefore(any(LocalDateTime.class)))
                    .thenReturn(Mono.just(5L));

            // when
            scheduler.cleanupExpiredTokens();

            // then
            verify(refreshTokenRepository).deleteByExpiresAtBefore(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("현재 시간 기준으로 만료된 토큰을 삭제한다")
        void deletesTokensExpiredBeforeNow() {
            // given
            LocalDateTime beforeExecution = LocalDateTime.now();
            when(refreshTokenRepository.deleteByExpiresAtBefore(any(LocalDateTime.class)))
                    .thenReturn(Mono.just(3L));

            // when
            scheduler.cleanupExpiredTokens();
            LocalDateTime afterExecution = LocalDateTime.now();

            // then
            ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
            verify(refreshTokenRepository).deleteByExpiresAtBefore(captor.capture());

            LocalDateTime capturedTime = captor.getValue();
            assertThat(capturedTime).isAfterOrEqualTo(beforeExecution);
            assertThat(capturedTime).isBeforeOrEqualTo(afterExecution);
        }

        @Test
        @DisplayName("삭제된 토큰 수를 로그로 출력한다")
        void logsDeletedTokenCount() {
            // given
            when(refreshTokenRepository.deleteByExpiresAtBefore(any(LocalDateTime.class)))
                    .thenReturn(Mono.just(10L));

            // when - 로그 확인은 별도 테스트 도구 필요, 여기서는 실행만 확인
            scheduler.cleanupExpiredTokens();

            // then
            verify(refreshTokenRepository).deleteByExpiresAtBefore(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("삭제할 토큰이 없어도 정상 동작한다")
        void handlesNoExpiredTokens() {
            // given
            when(refreshTokenRepository.deleteByExpiresAtBefore(any(LocalDateTime.class)))
                    .thenReturn(Mono.just(0L));

            // when
            scheduler.cleanupExpiredTokens();

            // then
            verify(refreshTokenRepository).deleteByExpiresAtBefore(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("DB 오류 시에도 예외를 발생시키지 않는다")
        void handlesDbError() {
            // given
            when(refreshTokenRepository.deleteByExpiresAtBefore(any(LocalDateTime.class)))
                    .thenReturn(Mono.error(new RuntimeException("DB error")));

            // when - 예외가 발생하지 않아야 함
            scheduler.cleanupExpiredTokens();

            // then
            verify(refreshTokenRepository).deleteByExpiresAtBefore(any(LocalDateTime.class));
        }
    }
}
