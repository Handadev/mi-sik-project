package org.mesik.admin.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SuperAdminProperties 테스트")
class SuperAdminPropertiesTest {

    @Test
    @DisplayName("기본적으로 슈퍼 관리자 생성이 활성화되어 있다")
    void should_be_enabled_by_default() {
        SuperAdminProperties properties = new SuperAdminProperties();

        assertThat(properties.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("기본 이메일은 superadmin@matzip.com이다")
    void should_have_default_email() {
        SuperAdminProperties properties = new SuperAdminProperties();

        assertThat(properties.getEmail()).isEqualTo("superadmin@matzip.com");
    }

    @Test
    @DisplayName("기본 비밀번호는 SuperAdmin123!이다")
    void should_have_default_password() {
        SuperAdminProperties properties = new SuperAdminProperties();

        assertThat(properties.getPassword()).isEqualTo("SuperAdmin123!");
    }

    @Test
    @DisplayName("기본 이름은 슈퍼 관리자이다")
    void should_have_default_name() {
        SuperAdminProperties properties = new SuperAdminProperties();

        assertThat(properties.getName()).isEqualTo("슈퍼 관리자");
    }

    @Test
    @DisplayName("모든 속성을 설정할 수 있다")
    void should_allow_setting_all_properties() {
        SuperAdminProperties properties = new SuperAdminProperties();

        properties.setEnabled(false);
        properties.setEmail("admin@test.com");
        properties.setPassword("TestPassword123!");
        properties.setName("테스트 관리자");

        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getEmail()).isEqualTo("admin@test.com");
        assertThat(properties.getPassword()).isEqualTo("TestPassword123!");
        assertThat(properties.getName()).isEqualTo("테스트 관리자");
    }
}
