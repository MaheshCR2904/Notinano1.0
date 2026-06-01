package com.notinano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NotinanoApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotinanoApplication.class, args);
    }
}
