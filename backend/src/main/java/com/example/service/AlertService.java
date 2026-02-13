package com.example.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertService {
    private static final long DAILY_EVENT_THRESHOLD = 50;

    public Optional<String> evaluateDailyAlert(
            LocalDate date,
            long totalEvents,
            Map<Integer, Long> hourlyEvents
    ) {

        if (totalEvents > DAILY_EVENT_THRESHOLD) {
            return Optional.of(
                    "⚠️ High activity alert on " + date +
                            ": " + totalEvents + " events detected."
            );
        }

        long peak = hourlyEvents.values().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);

        if (peak > 20) {
            return Optional.of(
                    "⚠️ Peak-hour surge detected on " + date +
                            ": " + peak + " events in one hour."
            );
        }

        return Optional.empty();
    }
}
