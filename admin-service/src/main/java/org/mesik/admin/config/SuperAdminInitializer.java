package org.mesik.admin.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.repository.AdminRepository;
import org.mesik.admin.service.OtpService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminInitializer implements ApplicationRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final SuperAdminProperties superAdminProperties;
    private final OtpService otpService;

    @Override
    public void run(ApplicationArguments args) {
        if (!superAdminProperties.isEnabled()) {
            log.info("슈퍼 관리자 자동 생성이 비활성화되어 있습니다.");
            return;
        }

        adminRepository.existsByEmail(superAdminProperties.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        log.info("슈퍼 관리자 계정이 이미 존재합니다: {}", superAdminProperties.getEmail());
                        return adminRepository.findByEmail(superAdminProperties.getEmail())
                                .flatMap(admin -> {
                                    if (admin.getRole() != AdminRole.SUPER_ADMIN) {
                                        log.info("기존 계정을 슈퍼 관리자로 업그레이드합니다: {}", admin.getEmail());
                                        Admin upgraded = admin.toBuilder()
                                                .role(AdminRole.SUPER_ADMIN)
                                                .build();
                                        return adminRepository.save(upgraded);
                                    }
                                    return reactor.core.publisher.Mono.just(admin);
                                });
                    }

                    log.info("슈퍼 관리자 계정을 생성합니다: {}", superAdminProperties.getEmail());

                    String otpSecret = otpService.generateSecret();
                    String totpUri = otpService.generateTotpUri(superAdminProperties.getEmail(), otpSecret);

                    Admin superAdmin = Admin.builder()
                            .email(superAdminProperties.getEmail())
                            .password(passwordEncoder.encode(superAdminProperties.getPassword()))
                            .name(superAdminProperties.getName())
                            .role(AdminRole.SUPER_ADMIN)
                            .status(AdminStatus.ACTIVE)
                            .emailVerified(true)
                            .otpSecret(otpSecret)
                            .otpEnabled(true)
                            .loginFailCount(0)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return adminRepository.save(superAdmin)
                            .doOnSuccess(saved -> {
                                log.info("========================================");
                                log.info("슈퍼 관리자 OTP 설정 정보");
                                log.info("Google Authenticator에 아래 URI를 등록하세요:");
                                log.info("TOTP URI: {}", totpUri);
                                log.info("또는 Secret Key를 직접 입력: {}", otpSecret);
                                log.info("========================================");
                            });
                })
                .doOnSuccess(admin -> log.info("슈퍼 관리자 계정 준비 완료: {} ({})", admin.getEmail(), admin.getRole()))
                .doOnError(error -> log.error("슈퍼 관리자 계정 생성 실패", error))
                .subscribe();
    }
}
