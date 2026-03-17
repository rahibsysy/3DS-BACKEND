package com.sg.threedsecure.webauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WebAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebAuthApplication.class, args);
    }

}
