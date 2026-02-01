package org.mesik.admin.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.domain.entity.Admin;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.repository.AdminRepository;
import org.mesik.admin.service.OtpService;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SuperAdminInitializer 테스트")
class SuperAdminInitializerTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private OtpService otpService;

    @Mock
    private ApplicationArguments applicationArguments;

    private SuperAdminProperties properties;
    private SuperAdminInitializer initializer;

    @BeforeEach
    void setUp() {
        properties = new SuperAdminProperties();
        initializer = new SuperAdminInitializer(adminRepository, passwordEncoder, properties, otpService);
    }

    @Test
    @DisplayName("슈퍼 관리자가 존재하지 않으면 새로 생성한다")
    void should_create_super_admin_when_not_exists() {
        when(adminRepository.existsByEmail(anyString())).thenReturn(Mono.just(false));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_password");
        when(otpService.generateSecret()).thenReturn("test_otp_secret");
        when(otpService.generateTotpUri(anyString(), anyString())).thenReturn("otpauth://totp/test");
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> {
            Admin admin = invocation.getArgument(0);
            return Mono.just(admin.toBuilder().id(1L).build());
        });

        initializer.run(applicationArguments);

        ArgumentCaptor<Admin> adminCaptor = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository, timeout(1000)).save(adminCaptor.capture());

        Admin savedAdmin = adminCaptor.getValue();
        assertThat(savedAdmin.getEmail()).isEqualTo("superadmin@matzip.com");
        assertThat(savedAdmin.getPassword()).isEqualTo("encoded_password");
        assertThat(savedAdmin.getName()).isEqualTo("슈퍼 관리자");
        assertThat(savedAdmin.getRole()).isEqualTo(AdminRole.SUPER_ADMIN);
        assertThat(savedAdmin.getStatus()).isEqualTo(AdminStatus.ACTIVE);
        assertThat(savedAdmin.getEmailVerified()).isTrue();
        assertThat(savedAdmin.getOtpEnabled()).isTrue();
        assertThat(savedAdmin.getOtpSecret()).isEqualTo("test_otp_secret");
    }

    @Test
    @DisplayName("슈퍼 관리자가 이미 존재하면 생성하지 않는다")
    void should_not_create_when_super_admin_exists() {
        Admin existingAdmin = Admin.builder()
                .id(1L)
                .email("superadmin@matzip.com")
                .role(AdminRole.SUPER_ADMIN)
                .build();

        when(adminRepository.existsByEmail(anyString())).thenReturn(Mono.just(true));
        when(adminRepository.findByEmail(anyString())).thenReturn(Mono.just(existingAdmin));

        initializer.run(applicationArguments);

        verify(adminRepository, timeout(1000)).existsByEmail(anyString());
        verify(adminRepository, timeout(1000)).findByEmail(anyString());
        verify(adminRepository, never()).save(any(Admin.class));
    }

    @Test
    @DisplayName("기존 계정이 ADMIN이면 SUPER_ADMIN으로 업그레이드한다")
    void should_upgrade_admin_role_to_super_admin() {
        Admin existingAdmin = Admin.builder()
                .id(1L)
                .email("superadmin@matzip.com")
                .role(AdminRole.ADMIN)
                .status(AdminStatus.ACTIVE)
                .build();

        when(adminRepository.existsByEmail(anyString())).thenReturn(Mono.just(true));
        when(adminRepository.findByEmail(anyString())).thenReturn(Mono.just(existingAdmin));
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        initializer.run(applicationArguments);

        ArgumentCaptor<Admin> adminCaptor = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository, timeout(1000)).save(adminCaptor.capture());

        Admin upgradedAdmin = adminCaptor.getValue();
        assertThat(upgradedAdmin.getRole()).isEqualTo(AdminRole.SUPER_ADMIN);
    }

    @Test
    @DisplayName("초기화가 비활성화되어 있으면 아무것도 하지 않는다")
    void should_do_nothing_when_disabled() {
        properties.setEnabled(false);

        initializer.run(applicationArguments);

        verifyNoInteractions(adminRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("커스텀 설정으로 슈퍼 관리자를 생성한다")
    void should_create_super_admin_with_custom_properties() {
        properties.setEmail("custom@matzip.com");
        properties.setPassword("CustomPass123!");
        properties.setName("커스텀 관리자");

        when(adminRepository.existsByEmail("custom@matzip.com")).thenReturn(Mono.just(false));
        when(passwordEncoder.encode("CustomPass123!")).thenReturn("encoded_custom_password");
        when(otpService.generateSecret()).thenReturn("custom_otp_secret");
        when(otpService.generateTotpUri(anyString(), anyString())).thenReturn("otpauth://totp/custom");
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> {
            Admin admin = invocation.getArgument(0);
            return Mono.just(admin.toBuilder().id(1L).build());
        });

        initializer.run(applicationArguments);

        ArgumentCaptor<Admin> adminCaptor = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository, timeout(1000)).save(adminCaptor.capture());

        Admin savedAdmin = adminCaptor.getValue();
        assertThat(savedAdmin.getEmail()).isEqualTo("custom@matzip.com");
        assertThat(savedAdmin.getPassword()).isEqualTo("encoded_custom_password");
        assertThat(savedAdmin.getName()).isEqualTo("커스텀 관리자");
    }
}
