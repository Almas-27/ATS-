package com.ats;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Smart Recruitment & Applicant Tracking System (ATS) backend.
 *
 * All sub-packages (controller, service, repository, entity, dto, mapper,
 * exception, config, security) live under "com.ats" so Spring Boot's
 * component scanning discovers them automatically.
 */
@SpringBootApplication
public class AtsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AtsApplication.class, args);
    }
}
