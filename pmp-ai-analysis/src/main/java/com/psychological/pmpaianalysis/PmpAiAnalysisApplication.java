package com.psychological.pmpaianalysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
public class PmpAiAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmpAiAnalysisApplication.class, args);
    }
}
