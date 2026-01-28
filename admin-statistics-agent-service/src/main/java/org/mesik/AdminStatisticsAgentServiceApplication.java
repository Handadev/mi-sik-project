package org.mesik;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan("org.mesik.adminstatisticsagent.config")
public class AdminStatisticsAgentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminStatisticsAgentServiceApplication.class, args);
    }

}
