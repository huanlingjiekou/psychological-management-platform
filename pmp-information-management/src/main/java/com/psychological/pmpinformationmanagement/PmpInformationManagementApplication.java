package com.psychological.pmpinformationmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.psychological")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.psychological.common.api.feign")
public class PmpInformationManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpInformationManagementApplication.class, args);
    }
}
