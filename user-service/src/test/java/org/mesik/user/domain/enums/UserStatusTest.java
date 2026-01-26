package org.mesik.user.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserStatus Enum 테스트")
class UserStatusTest {

    @Test
    @DisplayName("ACTIVE 값이 존재해야 한다")
    void should_have_active_value() {
        UserStatus status = UserStatus.ACTIVE;
        assertThat(status.name()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("SUSPENDED 값이 존재해야 한다")
    void should_have_suspended_value() {
        UserStatus status = UserStatus.SUSPENDED;
        assertThat(status.name()).isEqualTo("SUSPENDED");
    }

    @Test
    @DisplayName("DELETED 값이 존재해야 한다")
    void should_have_deleted_value() {
        UserStatus status = UserStatus.DELETED;
        assertThat(status.name()).isEqualTo("DELETED");
    }

    @Test
    @DisplayName("UserStatus는 3개의 값만 가져야 한다")
    void should_have_exactly_three_values() {
        assertThat(UserStatus.values()).hasSize(3);
    }

    @ParameterizedTest
    @CsvSource({"ACTIVE", "SUSPENDED", "DELETED"})
    @DisplayName("문자열로부터 Enum 변환이 가능해야 한다")
    void should_convert_from_string(String value) {
        UserStatus status = UserStatus.valueOf(value);
        assertThat(status).isNotNull();
    }
}
