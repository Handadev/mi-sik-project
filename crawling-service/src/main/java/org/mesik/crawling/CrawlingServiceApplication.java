package org.mesik.crawling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrawlingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrawlingServiceApplication.class, args);
    }

}
