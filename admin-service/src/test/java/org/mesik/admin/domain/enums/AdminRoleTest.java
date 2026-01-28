package org.mesik.admin.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AdminRole Enum 테스트")
class AdminRoleTest {

    @Test
    @DisplayName("SUPER_ADMIN 역할이 존재한다")
    void should_have_super_admin_role() {
        assertThat(AdminRole.SUPER_ADMIN).isNotNull();
        assertThat(AdminRole.SUPER_ADMIN.getDescription()).isEqualTo("슈퍼 관리자");
    }

    @Test
    @DisplayName("ADMIN 역할이 존재한다")
    void should_have_admin_role() {
        assertThat(AdminRole.ADMIN).isNotNull();
        assertThat(AdminRole.ADMIN.getDescription()).isEqualTo("일반 관리자");
    }

    @Test
    @DisplayName("VIEWER 역할이 존재한다")
    void should_have_viewer_role() {
        assertThat(AdminRole.VIEWER).isNotNull();
        assertThat(AdminRole.VIEWER.getDescription()).isEqualTo("조회 전용");
    }

    @Test
    @DisplayName("역할 총 3개가 존재한다")
    void should_have_three_roles() {
        assertThat(AdminRole.values()).hasSize(3);
    }
}
