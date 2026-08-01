package com.antigravity.dto;

import java.util.Map;

/**
 * Data Transfer Object containing disease diagnosis predictions, confidence metrics, and remedies.
 */
public class PredictionResponse {

    private String diseaseName;
    private String status; // "HEALTHY" or "DISEASED"
    private double confidence; // Percentage e.g. 96.5
    private String description;
    private String remedy;
    private Map<String, Double> classProbabilities;

    public PredictionResponse() {
    }

    public PredictionResponse(String diseaseName, String status, double confidence, String description, String remedy, Map<String, Double> classProbabilities) {
        this.diseaseName = diseaseName;
        this.status = status;
        this.confidence = confidence;
        this.description = description;
        this.remedy = remedy;
        this.classProbabilities = classProbabilities;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRemedy() {
        return remedy;
    }

    public void setRemedy(String remedy) {
        this.remedy = remedy;
    }

    public Map<String, Double> getClassProbabilities() {
        return classProbabilities;
    }

    public void setClassProbabilities(Map<String, Double> classProbabilities) {
        this.classProbabilities = classProbabilities;
    }
}
