package org.mesik.admin.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.domain.entity.AdminLoginHistory;
import org.mesik.admin.domain.enums.LoginResult;
import org.mesik.admin.repository.AdminLoginHistoryRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginHistoryService 테스트")
class LoginHistoryServiceTest {

    @Mock
    private AdminLoginHistoryRepository loginHistoryRepository;

    @InjectMocks
    private LoginHistoryService loginHistoryService;

    @Test
    @DisplayName("로그인 이력을 기록한다")
    void should_record_login_history() {
        when(loginHistoryRepository.save(any(AdminLoginHistory.class)))
                .thenAnswer(invocation -> {
                    AdminLoginHistory history = invocation.getArgument(0);
                    return Mono.just(AdminLoginHistory.builder()
                            .id(1L)
                            .adminId(history.getAdminId())
                            .result(history.getResult())
                            .ipAddress(history.getIpAddress())
                            .userAgent(history.getUserAgent())
                            .build());
                });

        StepVerifier.create(loginHistoryService.recordLogin(
                        1L,
                        LoginResult.SUCCESS,
                        "192.168.1.1",
                        "Mozilla/5.0"))
                .assertNext(history -> {
                    assertThat(history.getAdminId()).isEqualTo(1L);
                    assertThat(history.getResult()).isEqualTo(LoginResult.SUCCESS);
                    assertThat(history.getIpAddress()).isEqualTo("192.168.1.1");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("로그인 실패 이력을 기록한다")
    void should_record_login_failure() {
        when(loginHistoryRepository.save(any(AdminLoginHistory.class)))
                .thenAnswer(invocation -> {
                    AdminLoginHistory history = invocation.getArgument(0);
                    return Mono.just(AdminLoginHistory.builder()
                            .id(1L)
                            .adminId(history.getAdminId())
                            .result(history.getResult())
                            .ipAddress(history.getIpAddress())
                            .userAgent(history.getUserAgent())
                            .build());
                });

        StepVerifier.create(loginHistoryService.recordLogin(
                        1L,
                        LoginResult.FAIL_PASSWORD,
                        "192.168.1.1",
                        "Mozilla/5.0"))
                .assertNext(history -> {
                    assertThat(history.getResult()).isEqualTo(LoginResult.FAIL_PASSWORD);
                })
                .verifyComplete();
    }
}
