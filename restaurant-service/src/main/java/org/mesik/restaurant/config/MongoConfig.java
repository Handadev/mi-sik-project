package org.mesik.restaurant.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.config.converter.MainCategoryReadConverter;
import org.mesik.restaurant.config.converter.MichelinTypeReadConverter;
import org.mesik.restaurant.config.converter.ParkingStatusReadConverter;
import org.mesik.restaurant.config.converter.ProvinceReadConverter;
import org.mesik.restaurant.config.converter.RibbonTypeReadConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

import java.util.List;

@Slf4j
@Configuration
@EnableReactiveMongoRepositories(basePackages = "org.mesik.restaurant.repository")
@EnableReactiveMongoAuditing
public class MongoConfig extends AbstractReactiveMongoConfiguration {

    @Value("${spring.data.mongodb.uri:mongodb://localhost:27017/test}")
    private String mongoUri;

    @Override
    protected String getDatabaseName() {
        ConnectionString connectionString = new ConnectionString(mongoUri);
        String dbName = connectionString.getDatabase();
        log.info("MongoDB database name: {}", dbName);
        return dbName != null ? dbName : "test";
    }

    @Override
    @Bean
    @Primary
    public MongoClient reactiveMongoClient() {
        log.info("Creating MongoDB client with URI: {}", mongoUri.replaceAll(":[^:@]+@", ":****@"));
        ConnectionString connectionString = new ConnectionString(mongoUri);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(settings);
    }

    @Bean
    @Override
    public MongoCustomConversions customConversions() {
        return new MongoCustomConversions(List.of(
                new ProvinceReadConverter(),
                new MichelinTypeReadConverter(),
                new RibbonTypeReadConverter(),
                new ParkingStatusReadConverter(),
                new MainCategoryReadConverter()
        ));
    }
}
