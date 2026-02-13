package com.example.service;

import com.example.repository.EventRepository;
import org.springframework.cache.annotation.Cacheable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventSummaryService {

    private final EventRepository eventRepository;
    private final LLMService llmService;
    private final AlertService alertService;
    private final ConfidenceScoringService confidenceScoringService;

    @Cacheable(
            value = "dailySummary",
            key = "#date"
    )
    public Map<String, Object> getDailySummary(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        long totalEvents = eventRepository.countDaily(start, end);

        List<Object[]> hourlyRaw = eventRepository.countHourly(start, end);
        Map<Integer, Long> hourlyEvents = new HashMap<>();

        for (Object[] row : hourlyRaw) {
            Integer hour = ((Number) row[0]).intValue();
            Long count = ((Number) row[1]).longValue();
            hourlyEvents.put(hour, count);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("date", date);
        response.put("totalEvents", totalEvents);
        response.put("hourlyEvents", hourlyEvents);

        Optional<String> alert =
                alertService.evaluateDailyAlert(date, totalEvents, hourlyEvents);

        alert.ifPresent(msg -> response.put("alert", msg));

        return response;

    }

    public Map<String, String> getDailyNarrative(LocalDate date) {

        Map<String, Object> data = getDailySummary(date);

        long totalEvents = (long) data.get("totalEvents");
        Map<Integer, Long> hourlyEvents =
                (Map<Integer, Long>) data.get("hourlyEvents");

        StringBuilder summary = new StringBuilder();


        String activityLevel;
        if (totalEvents < 5) {
            activityLevel = "low";
        } else if (totalEvents <= 20) {
            activityLevel = "moderate";
        } else {
            activityLevel = "high";
        }

        summary.append("On ").append(date)
                .append(", activity levels were ")
                .append(activityLevel)
                .append(". ");


        if (!hourlyEvents.isEmpty()) {

            long maxCount = hourlyEvents.values()
                    .stream()
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0);

            List<Integer> peakHours = hourlyEvents.entrySet()
                    .stream()
                    .filter(e -> e.getValue() == maxCount)
                    .map(Map.Entry::getKey)
                    .sorted()
                    .toList();

            int peakHour = peakHours.get(0);
            String timeOfDay = timeOfDayLabel(peakHour);

            summary.append("A noticeable rise was observed during the ")
                    .append(timeOfDay)
                    .append(". ");
        }


        if (totalEvents > 0) {
            summary.append(
                    "Most detections were high-confidence, indicating reliable observations."
            );
        } else {
            summary.append("No significant activity was recorded.");
        }

        Map<String, String> response = new HashMap<>();
        response.put("date", date.toString());
        response.put("summary", summary.toString());

        return response;
    }


    private String timeOfDayLabel(int hour) {
        if (hour >= 5 && hour <= 11) return "morning";
        if (hour >= 12 && hour <= 16) return "afternoon";
        if (hour >= 17 && hour <= 21) return "evening";
        return "night";
    }


    private String timeOfDay(int hour) {
        if (hour >= 5 && hour < 12) return "morning";
        if (hour >= 12 && hour < 17) return "afternoon";
        if (hour >= 17 && hour < 21) return "evening";
        return "night";
    }

    private String formatHour(int hour) {
        if (hour == 0) return "12 AM";
        if (hour < 12) return hour + " AM";
        if (hour == 12) return "12 PM";
        return (hour - 12) + " PM";
    }
    private Map<String, Long> getConfidenceSummary(LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<Object[]> raw =
                eventRepository.countByConfidenceLevel(start, end);

        Map<String, Long> confidenceMap = new HashMap<>();

        for (Object[] row : raw) {
            String level = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            confidenceMap.put(level, count);
        }

        return confidenceMap;
    }

    @Cacheable(
            value = "dailyNarrativeAI",
            key = "#date"
    )
    public Map<String, Object> getDailyNarrativeAI(LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        Map<String, Object> summaryData = getDailySummary(date);

        long totalEvents = ((Number) summaryData.get("totalEvents")).longValue();
        Map<Integer, Long> hourlyEvents =
                (Map<Integer, Long>) summaryData.get("hourlyEvents");


        Double avgConfidenceObj =
                eventRepository.averageConfidence(start, end);

        double avgConfidence =
                avgConfidenceObj != null ? avgConfidenceObj : 0.0;

        //  Build AI prompt
        String prompt = buildPrompt(date, totalEvents, hourlyEvents);

        //  Call LLM
        String aiNarrative = llmService.generateNarrative(prompt).trim();

        //  Compute Risk Score
        double score =
                confidenceScoringService.computeScore(totalEvents, avgConfidence);

        // 🏷 Convert score → Human Readable Label
        String label =
                confidenceScoringService.label(score);


        Map<String, Object> response = new HashMap<>();
        response.put("date", date.toString());
        response.put("summary", aiNarrative);
        response.put("riskLevel", label);

        return response;
    }



    private String buildPrompt(
            LocalDate date,
            long totalEvents,
            Map<Integer, Long> hourlyEvents
    ) {
        return """
You are an analytics assistant.

TASK:
Write a short, natural, human-friendly daily activity summary.

RULES:
- Do NOT repeat the input data
- Do NOT include numbers unless necessary
- Avoid technical language
- Mention peak activity time naturally
- Keep it to 2–3 sentences

DATA:
Date: %s
Total events: %d
Hourly distribution: %s
""".formatted(date, totalEvents, hourlyEvents);
    }
}


