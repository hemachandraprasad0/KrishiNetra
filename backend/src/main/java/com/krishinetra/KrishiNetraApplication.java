package com.krishinetra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * KrishiNetra application entry point.
 * Spring Boot is used for REST API hosting; database access is implemented with Core JDBC.
 */
@SpringBootApplication
public class KrishiNetraApplication {
    public static void main(String[] args) {
        SpringApplication.run(KrishiNetraApplication.class, args);
    }
}
