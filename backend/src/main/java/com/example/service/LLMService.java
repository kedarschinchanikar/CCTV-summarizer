package com.example.service;

import org.springframework.stereotype.Service;

@Service
public class LLMService {
    public String generateNarrative(String prompt) {
        return """
    Activity levels were moderate, with a noticeable rise during the late morning.
    Most detections were high-confidence, indicating reliable observations.
    """;
    }

}
