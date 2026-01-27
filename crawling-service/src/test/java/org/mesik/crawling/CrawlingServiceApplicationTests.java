package org.mesik.crawling;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Disabled("MongoDB 연결 필요 - 통합 테스트 환경에서만 실행")
class CrawlingServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
