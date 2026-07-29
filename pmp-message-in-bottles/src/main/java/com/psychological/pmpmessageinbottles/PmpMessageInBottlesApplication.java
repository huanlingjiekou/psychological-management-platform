package com.psychological.pmpmessageinbottles;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@SpringBootApplication
@EnableElasticsearchRepositories
@EnableFeignClients(basePackages = "com.psychological.common.api.feign")
@ComponentScan(basePackages = {"com.psychological.pmpmessageinbottles", "com.psychological.common.api.config"})
public class PmpMessageInBottlesApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpMessageInBottlesApplication.class, args);
    }
}