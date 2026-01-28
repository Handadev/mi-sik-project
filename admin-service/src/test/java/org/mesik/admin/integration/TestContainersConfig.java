package org.mesik.admin.integration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.utility.DockerImageName;

import io.r2dbc.spi.ConnectionFactory;

/**
 * Testcontainers 기반 통합 테스트 설정
 * MariaDB 컨테이너를 사용하여 실제 데이터베이스 환경에서 테스트 수행
 */
@TestConfiguration
public class TestContainersConfig {

    /**
     * MariaDB Testcontainer 설정
     */
    @SuppressWarnings("resource")
    public static MariaDBContainer<?> mariaDBContainer = new MariaDBContainer<>(
            DockerImageName.parse("mariadb:11.4")
    )
            .withDatabaseName("admin_test")
            .withUsername("test")
            .withPassword("test")
            .withReuse(true);

    static {
        mariaDBContainer.start();
    }

    /**
     * R2DBC 연결 팩토리 초기화
     * 테스트 스키마를 자동으로 생성
     */
    @Bean
    public ConnectionFactoryInitializer initializer(ConnectionFactory connectionFactory) {
        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();
        initializer.setConnectionFactory(connectionFactory);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema-test.sql"));
        initializer.setDatabasePopulator(populator);

        return initializer;
    }
}
