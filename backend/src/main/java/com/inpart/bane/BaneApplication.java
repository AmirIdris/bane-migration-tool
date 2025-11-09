package com.inpart.bane;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application for the Bane Migration Tool.
 * This application provides REST APIs to migrate clients from LegacyCRM to NewConnect.
 */
@SpringBootApplication
public class BaneApplication {

    public static void main(String[] args) {
        SpringApplication.run(BaneApplication.class, args);
    }
}

