package com.psychological.pmpkeyobjecttracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.psychological")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.psychological.common.api.feign")
public class PmpKeyObjectTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpKeyObjectTrackingApplication.class, args);
    }
}
