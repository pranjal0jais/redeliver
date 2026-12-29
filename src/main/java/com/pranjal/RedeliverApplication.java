package com.pranjal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RedeliverApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedeliverApplication.class, args);
    }

}
