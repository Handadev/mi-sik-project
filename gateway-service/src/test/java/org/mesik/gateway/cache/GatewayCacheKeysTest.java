package org.mesik.gateway.cache;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("GatewayCacheKeys 테스트")
class GatewayCacheKeysTest {

    @Test
    @DisplayName("IP 기반 Rate Limit 키 생성 - 정상")
    void rateByIp_validIp_returnsFormattedKey() {
        String ip = "192.168.1.1";

        String result = GatewayCacheKeys.rateByIp(ip);

        assertThat(result).isEqualTo("gateway:rate:ip:192.168.1.1");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("IP 기반 Rate Limit 키 생성 - null 또는 빈 문자열이면 예외")
    void rateByIp_nullOrEmpty_throwsException(String ip) {
        assertThatThrownBy(() -> GatewayCacheKeys.rateByIp(ip))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("IP");
    }

    @Test
    @DisplayName("사용자 기반 Rate Limit 키 생성 - 정상")
    void rateByUser_validUserId_returnsFormattedKey() {
        String userId = "user-123";

        String result = GatewayCacheKeys.rateByUser(userId);

        assertThat(result).isEqualTo("gateway:rate:user:user-123");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("사용자 기반 Rate Limit 키 생성 - null 또는 빈 문자열이면 예외")
    void rateByUser_nullOrEmpty_throwsException(String userId) {
        assertThatThrownBy(() -> GatewayCacheKeys.rateByUser(userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User ID");
    }

    @Test
    @DisplayName("관리자 AI Rate Limit 키 생성 - 정상")
    void rateByAdmin_validAdminId_returnsFormattedKey() {
        String adminId = "admin-456";

        String result = GatewayCacheKeys.rateByAdmin(adminId);

        assertThat(result).isEqualTo("gateway:rate:admin:admin-456");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("관리자 AI Rate Limit 키 생성 - null 또는 빈 문자열이면 예외")
    void rateByAdmin_nullOrEmpty_throwsException(String adminId) {
        assertThatThrownBy(() -> GatewayCacheKeys.rateByAdmin(adminId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Admin ID");
    }

    @Test
    @DisplayName("TTL 키 접두사 확인")
    void ttlPrefix_returnsCorrectPrefix() {
        assertThat(GatewayCacheKeys.TTL_PREFIX).isEqualTo("gateway:");
    }
}
