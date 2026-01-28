package org.mesik.admin.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AdminStatus Enum 테스트")
class AdminStatusTest {

    @Test
    @DisplayName("ACTIVE 상태가 존재한다")
    void should_have_active_status() {
        assertThat(AdminStatus.ACTIVE).isNotNull();
        assertThat(AdminStatus.ACTIVE.getDescription()).isEqualTo("활성");
    }

    @Test
    @DisplayName("SUSPENDED 상태가 존재한다")
    void should_have_suspended_status() {
        assertThat(AdminStatus.SUSPENDED).isNotNull();
        assertThat(AdminStatus.SUSPENDED.getDescription()).isEqualTo("정지됨");
    }

    @Test
    @DisplayName("DELETED 상태가 존재한다")
    void should_have_deleted_status() {
        assertThat(AdminStatus.DELETED).isNotNull();
        assertThat(AdminStatus.DELETED.getDescription()).isEqualTo("삭제됨");
    }

    @Test
    @DisplayName("상태 총 3개가 존재한다")
    void should_have_three_statuses() {
        assertThat(AdminStatus.values()).hasSize(3);
    }
}
