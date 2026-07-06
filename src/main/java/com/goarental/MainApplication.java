package com.goarental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MainApplication {
    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
        System.out.println("\n🚀 GOA CAR RENTAL WEB APP LIVE AT: http://localhost:8080/login");
    }
}