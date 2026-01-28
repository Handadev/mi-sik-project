package org.mesik;

import org.junit.jupiter.api.Test;
import org.mesik.adminstatisticsagent.config.TestConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestConfig.class)
@org.springframework.test.context.ActiveProfiles("test")
class AdminStatisticsAgentServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
