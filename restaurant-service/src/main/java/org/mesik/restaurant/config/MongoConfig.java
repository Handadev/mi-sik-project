package org.mesik.restaurant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Configuration
@EnableReactiveMongoRepositories(basePackages = "org.mesik.restaurant.repository")
@EnableReactiveMongoAuditing
public class MongoConfig {

}
