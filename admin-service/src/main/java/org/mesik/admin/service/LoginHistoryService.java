package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.domain.entity.AdminLoginHistory;
import org.mesik.admin.domain.enums.LoginResult;
import org.mesik.admin.repository.AdminLoginHistoryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginHistoryService {

    private final AdminLoginHistoryRepository loginHistoryRepository;

    public Mono<AdminLoginHistory> recordLogin(Long adminId, LoginResult result, String ipAddress, String userAgent) {
        AdminLoginHistory history = AdminLoginHistory.builder()
                .adminId(adminId)
                .result(result)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .createdAt(LocalDateTime.now())
                .build();

        return loginHistoryRepository.save(history)
                .doOnSuccess(saved -> log.debug("Login history recorded: adminId={}, result={}", adminId, result));
    }
}
