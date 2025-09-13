package com.example.thunderingherdcoalescing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ThunderingHerdCoalescingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThunderingHerdCoalescingApplication.class, args);
    }

}