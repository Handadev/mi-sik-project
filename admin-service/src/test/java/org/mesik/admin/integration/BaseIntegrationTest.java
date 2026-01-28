package org.mesik.admin.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * 통합 테스트 기본 클래스
 * Testcontainers를 사용하여 실제 MariaDB 환경에서 테스트 수행
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient(timeout = "30000")
@Testcontainers
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
public abstract class BaseIntegrationTest {

    @Container
    static final MariaDBContainer<?> mariaDB = new MariaDBContainer<>(
            DockerImageName.parse("mariadb:11.4")
    )
            .withDatabaseName("admin_test")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    protected WebTestClient webTestClient;

    @Autowired
    protected DatabaseClient databaseClient;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () ->
                String.format("r2dbc:mariadb://%s:%d/admin_test",
                        mariaDB.getHost(),
                        mariaDB.getMappedPort(3306)));
        registry.add("spring.r2dbc.username", mariaDB::getUsername);
        registry.add("spring.r2dbc.password", mariaDB::getPassword);
    }

    @BeforeEach
    void cleanupDatabase() {
        // 테스트 전 데이터 정리
        databaseClient.sql("DELETE FROM admin_login_histories").then().block();
        databaseClient.sql("DELETE FROM admin_refresh_tokens").then().block();
        databaseClient.sql("DELETE FROM reports").then().block();
        databaseClient.sql("DELETE FROM admins").then().block();
    }
}
