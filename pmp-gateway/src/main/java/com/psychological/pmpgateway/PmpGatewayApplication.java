package com.psychological.pmpgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.psychological")
public class PmpGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpGatewayApplication.class, args);
    }
}
