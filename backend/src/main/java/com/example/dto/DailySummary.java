package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
@AllArgsConstructor
public class DailySummary {
    private LocalDate date;
    private long totalEvents;
    private Map<Integer, Long> hourlyEvents;
}

