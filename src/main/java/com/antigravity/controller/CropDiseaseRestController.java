package com.antigravity.controller;

import com.antigravity.dto.PredictionResponse;
import com.antigravity.service.DiseasePredictionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * REST Controller providing disease classification endpoints for crop leaf image uploads.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CropDiseaseRestController {

    private final DiseasePredictionService predictionService;

    public CropDiseaseRestController(DiseasePredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Crop Disease Detection API",
                "engine", "DeepLearning4J (DL4J) CNN"
        ));
    }

    @PostMapping("/predict")
    public ResponseEntity<?> predictDisease(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please upload a valid image file."));
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid file type. Only image files (JPG, PNG, etc.) are allowed."));
        }

        try {
            PredictionResponse response = predictionService.predict(file.getInputStream());
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to analyze image: " + e.getMessage()));
        }
    }
}
