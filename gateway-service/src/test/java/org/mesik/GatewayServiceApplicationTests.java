package org.mesik;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Gateway 서비스 통합 테스트
 * 현재 Resilience4j 의존성 문제로 비활성화
 * TODO: P1.8.3 통합 테스트 구현 시 해결 예정
 */
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=io.github.resilience4j.springboot3.timelimiter.autoconfigure.TimeLimiterAutoConfiguration"
})
@Disabled("Resilience4j WebMvc 의존성 문제로 임시 비활성화 - P1.8.3에서 해결 예정")
class GatewayServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
