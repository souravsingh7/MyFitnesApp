package com.fitness.airecommendation.config;


import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@EnableMongoAuditing
@AllArgsConstructor
public class MongoConfig {

    MongoTemplate mongoTemplate;

    @PostConstruct
    public void checkDb() {
        System.out.println(">>> CONNECTED DATABASE = " + mongoTemplate.getDb().getName());
    }

}
