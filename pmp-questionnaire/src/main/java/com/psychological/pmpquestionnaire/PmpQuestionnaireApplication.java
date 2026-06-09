package com.psychological.pmpquestionnaire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.psychological")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.psychological.common.api.feign")
public class PmpQuestionnaireApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpQuestionnaireApplication.class, args);
    }
}
