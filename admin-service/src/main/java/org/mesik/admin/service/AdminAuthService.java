package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.config.JwtProperties;
import org.mesik.admin.config.MailProperties;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.domain.enums.LoginResult;
import org.mesik.admin.dto.request.AdminLoginRequest;
import org.mesik.admin.dto.request.AdminSignupRequest;
import org.mesik.admin.dto.request.OtpLoginRequest;
import org.mesik.admin.dto.response.AdminAuthResponse;
import org.mesik.admin.dto.response.OtpSetupResponse;
import org.mesik.admin.dto.response.TempTokenResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminJwtService jwtService;
    private final AdminRefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final OtpService otpService;
    private final LoginHistoryService loginHistoryService;
    private final JwtProperties jwtProperties;
    private final MailProperties mailProperties;

    public Mono<Admin> signup(AdminSignupRequest request) {
        return adminRepository.existsByEmail(request.email())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BusinessException(ErrorCode.DUPLICATE_EMAIL));
                    }

                    String emailVerifyToken = UUID.randomUUID().toString();
                    LocalDateTime now = LocalDateTime.now();

                    Admin admin = Admin.builder()
                            .email(request.email())
                            .password(passwordEncoder.encode(request.password()))
                            .name(request.name())
                            .role(AdminRole.ADMIN)
                            .status(AdminStatus.ACTIVE)
                            .emailVerified(false)
                            .otpEnabled(false)
                            .loginFailCount(0)
                            .emailVerifyToken(emailVerifyToken)
                            .emailVerifyExpiresAt(now.plus(mailProperties.getVerificationExpiry()))
                            .createdAt(now)
                            .updatedAt(now)
                            .build();

                    return adminRepository.save(admin)
                            .flatMap(savedAdmin ->
                                    emailService.sendVerificationEmail(savedAdmin.getEmail(), emailVerifyToken)
                                            .thenReturn(savedAdmin)
                            );
                });
    }

    public Mono<Admin> verifyEmail(String token) {
        return adminRepository.findByEmailVerifyToken(token)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN)))
                .flatMap(admin -> {
                    if (admin.getEmailVerified() != null && admin.getEmailVerified()) {
                        return Mono.error(new BusinessException(ErrorCode.EMAIL_ALREADY_VERIFIED));
                    }

                    if (admin.getEmailVerifyExpiresAt().isBefore(LocalDateTime.now())) {
                        return Mono.error(new BusinessException(ErrorCode.EMAIL_VERIFICATION_EXPIRED));
                    }

                    return adminRepository.save(admin.verifyEmail());
                });
    }

    public Mono<OtpSetupResponse> setupOtp(Long adminId) {
        return adminRepository.findById(adminId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_FOUND)))
                .flatMap(admin -> {
                    if (admin.getOtpEnabled() != null && admin.getOtpEnabled()) {
                        return Mono.error(new BusinessException(ErrorCode.OTP_ALREADY_ENABLED));
                    }

                    String secret = otpService.generateSecret();
                    String qrCode = otpService.generateQrCodeImage(admin.getEmail(), secret);

                    Admin updatedAdmin = admin.toBuilder()
                            .otpSecret(secret)
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return adminRepository.save(updatedAdmin)
                            .thenReturn(OtpSetupResponse.of(secret, qrCode));
                });
    }

    public Mono<Admin> verifyOtp(Long adminId, String otpCode) {
        return adminRepository.findById(adminId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_FOUND)))
                .flatMap(admin -> {
                    if (admin.getOtpSecret() == null) {
                        return Mono.error(new BusinessException(ErrorCode.OTP_NOT_ENABLED));
                    }

                    if (!otpService.verifyCode(admin.getOtpSecret(), otpCode)) {
                        return Mono.error(new BusinessException(ErrorCode.INVALID_OTP_CODE));
                    }

                    Admin enabledAdmin = admin.enableOtp(admin.getOtpSecret());
                    return adminRepository.save(enabledAdmin);
                });
    }

    public Mono<TempTokenResponse> login(AdminLoginRequest request, String ipAddress, String userAgent) {
        return adminRepository.findByEmail(request.email())
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS)))
                .flatMap(admin -> {
                    // 계정 잠금 확인
                    if (admin.isLocked()) {
                        return Mono.error(new BusinessException(ErrorCode.ADMIN_LOCKED));
                    }

                    // 비밀번호 검증
                    if (!passwordEncoder.matches(request.password(), admin.getPassword())) {
                        return handleLoginFailure(admin, ipAddress, userAgent);
                    }

                    // 계정 상태 확인
                    if (!admin.isActive()) {
                        return Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_ACTIVE));
                    }

                    // 이메일 인증 확인
                    if (admin.getEmailVerified() == null || !admin.getEmailVerified()) {
                        return Mono.error(new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED));
                    }

                    // OTP 등록 여부 확인
                    if (admin.getOtpEnabled() == null || !admin.getOtpEnabled()) {
                        return Mono.error(new BusinessException(ErrorCode.OTP_NOT_ENABLED));
                    }

                    // 로그인 실패 횟수 리셋 및 TempToken 발급
                    Admin resetAdmin = admin.resetLoginFailCount();
                    return adminRepository.save(resetAdmin)
                            .flatMap(savedAdmin -> {
                                String tempToken = jwtService.generateTempToken(savedAdmin);
                                return loginHistoryService.recordLogin(
                                                savedAdmin.getId(),
                                                LoginResult.SUCCESS,
                                                ipAddress,
                                                userAgent
                                        )
                                        .thenReturn(TempTokenResponse.of(
                                                tempToken,
                                                jwtProperties.getTempTokenExpirySeconds()
                                        ));
                            });
                });
    }

    public Mono<AdminAuthResponse> loginOtp(OtpLoginRequest request, String ipAddress, String userAgent) {
        // TempToken 검증
        try {
            jwtService.validateToken(request.tempToken());
        } catch (BusinessException e) {
            return Mono.error(e);
        }

        if (!jwtService.isTempToken(request.tempToken())) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
        }

        Long adminId = jwtService.getAdminIdFromToken(request.tempToken());

        return adminRepository.findById(adminId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_FOUND)))
                .flatMap(admin -> {
                    // OTP 코드 검증
                    if (!otpService.verifyCode(admin.getOtpSecret(), request.otpCode())) {
                        return loginHistoryService.recordLogin(
                                        adminId,
                                        LoginResult.FAIL_OTP,
                                        ipAddress,
                                        userAgent
                                )
                                .then(Mono.error(new BusinessException(ErrorCode.INVALID_OTP_CODE)));
                    }

                    // 마지막 로그인 시간 업데이트
                    Admin updatedAdmin = admin.updateLastLoginAt();
                    return adminRepository.save(updatedAdmin)
                            .flatMap(savedAdmin -> generateAuthResponse(savedAdmin))
                            .flatMap(response ->
                                    loginHistoryService.recordLogin(
                                                    adminId,
                                                    LoginResult.SUCCESS,
                                                    ipAddress,
                                                    userAgent
                                            )
                                            .thenReturn(response)
                            );
                });
    }

    public Mono<AdminAuthResponse> refreshTokens(String refreshToken) {
        return refreshTokenService.rotateRefreshToken(refreshToken)
                .flatMap(newRefreshToken ->
                        adminRepository.findById(newRefreshToken.getAdminId())
                                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_FOUND)))
                                .flatMap(admin -> {
                                    if (!admin.isActive()) {
                                        return refreshTokenService.deleteByToken(newRefreshToken.getToken())
                                                .then(Mono.error(new BusinessException(ErrorCode.ADMIN_NOT_ACTIVE)));
                                    }

                                    String accessToken = jwtService.generateAccessToken(admin);
                                    return Mono.just(new AdminAuthResponse(
                                            accessToken,
                                            newRefreshToken,
                                            jwtService.getAccessTokenExpiry()
                                    ));
                                })
                );
    }

    public Mono<Void> logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return Mono.empty();
        }
        return refreshTokenService.deleteByToken(refreshToken);
    }

    private Mono<TempTokenResponse> handleLoginFailure(Admin admin, String ipAddress, String userAgent) {
        Admin failedAdmin = admin.incrementLoginFailCount();
        return adminRepository.save(failedAdmin)
                .flatMap(savedAdmin ->
                        loginHistoryService.recordLogin(
                                        savedAdmin.getId(),
                                        LoginResult.FAIL_PASSWORD,
                                        ipAddress,
                                        userAgent
                                )
                                .then(Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS)))
                );
    }

    private Mono<AdminAuthResponse> generateAuthResponse(Admin admin) {
        String accessToken = jwtService.generateAccessToken(admin);

        return refreshTokenService.createRefreshToken(admin)
                .map(refreshToken -> new AdminAuthResponse(
                        accessToken,
                        refreshToken,
                        jwtService.getAccessTokenExpiry()
                ));
    }
}
