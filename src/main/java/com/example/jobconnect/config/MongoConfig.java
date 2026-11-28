package com.example.jobconnect.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;


@Configuration
@EnableMongoRepositories(basePackages = "com.example.jobconnect.repository.mongo")
public class MongoConfig {
}
