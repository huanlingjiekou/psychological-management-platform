package com.psychological.pmpauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.psychological")
@EnableDiscoveryClient
public class PmpAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpAuthApplication.class, args);
    }
}
