package com.example.service;

import org.springframework.stereotype.Service;

@Service
public class ConfidenceScoringService {

    public double computeScore(long totalEvents, double avgConfidence) {

        double volumeFactor = Math.min(totalEvents / 100.0, 1.0);

        double score =
                (avgConfidence * 0.7) +
                        (volumeFactor * 0.3);

        return Math.round(score * 100.0) / 100.0;
    }

    public String label(double score) {

        if (score >= 0.8) {
            return "HIGH";
        } else if (score >= 0.5) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }
}
