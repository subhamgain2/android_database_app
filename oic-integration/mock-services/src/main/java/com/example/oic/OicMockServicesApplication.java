package com.example.oic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class OicMockServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(OicMockServicesApplication.class, args);
    }
}
