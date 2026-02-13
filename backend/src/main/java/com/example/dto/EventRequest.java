package com.example.dto;

import lombok.Data;

@Data
public class EventRequest {
    private Long videoId;
    private String eventType;
    private Double confidence;
    private String timestamp;
}
