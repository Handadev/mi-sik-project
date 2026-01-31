package org.mesik.user.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.repository.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 만료된 Refresh Token 정리 스케줄러.
 * 매 시간 실행하여 만료된 토큰을 삭제합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpiredTokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * 만료된 Refresh Token을 정리합니다.
     * 매 시간 정각에 실행됩니다.
     */
    @Scheduled(cron = "${scheduler.cleanup.cron:0 0 * * * *}")
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        log.info("Starting expired token cleanup at {}", now);

        refreshTokenRepository.deleteByExpiresAtBefore(now)
                .doOnSuccess(count -> {
                    if (count > 0) {
                        log.info("Deleted {} expired refresh tokens", count);
                    } else {
                        log.debug("No expired refresh tokens to delete");
                    }
                })
                .doOnError(error -> log.error("Failed to cleanup expired tokens", error))
                .onErrorComplete()
                .subscribe();
    }
}
