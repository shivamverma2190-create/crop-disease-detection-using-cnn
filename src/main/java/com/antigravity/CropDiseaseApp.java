package com.antigravity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application entry point for Crop Disease Detection.
 */
@SpringBootApplication
public class CropDiseaseApp {

    private static final Logger log = LoggerFactory.getLogger(CropDiseaseApp.class);

    public static void main(String[] args) {
        log.info("==================================================");
        log.info(" Launching Crop Disease Detection Application     ");
        log.info(" DL4J Convolutional Neural Network Engine         ");
        log.info("==================================================");

        SpringApplication.run(CropDiseaseApp.class, args);

        log.info("==================================================");
        log.info(" Web UI running at: http://localhost:8081        ");
        log.info(" REST API endpoint: http://localhost:8081/api/predict ");
        log.info("==================================================");
    }
}
