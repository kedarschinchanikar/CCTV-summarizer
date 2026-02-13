package com.example.service;

import com.example.dto.DailySummary;
import com.example.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final EventRepository eventRepo;

    public Map<String, Object> dailySummary(LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<Object[]> rows = eventRepo.aggregateByTypeAndHour(start, end);

        Map<String, Map<String, Object>> summary = new HashMap<>();

        for (Object[] r : rows) {
            String type = (String) r[0];
            int hour = ((Number) r[1]).intValue();
            long count = (long) r[2];

            summary.putIfAbsent(type, new HashMap<>());
            Map<String, Object> s = summary.get(type);

            s.merge("total", count, (a, b) -> (long) a + (long) b);

            List<Integer> hours =
                    (List<Integer>) s.computeIfAbsent("activeHours", k -> new ArrayList<>());
            hours.add(hour);

            Long peakCount = (Long) s.getOrDefault("peakCount", 0L);
            if (count > peakCount) {
                s.put("peakHour", hour);
                s.put("peakCount", count);
            }
        }

        return Map.of(
                "date", date.toString(),
                "summary", summary
        );
    }
}


