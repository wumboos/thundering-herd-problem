package com.demo.loadtester;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties
public class LoadTesterServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoadTesterServiceApplication.class, args);
        System.out.println("Load Tester Service started successfully on port 8090");
    }
}