package com.example.controller;

import com.example.service.EventSummaryService;
import com.example.service.PdfReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final EventSummaryService eventSummaryService;
    private final PdfReportService pdfReportService;


    @GetMapping
    public Map<String, Object> getDailySummary(
            @RequestParam("date") LocalDate date) {

        return eventSummaryService.getDailySummary(date);
    }


    @GetMapping("/daily/narrative")
    public Map<String, String> dailyNarrative(
            @RequestParam LocalDate date) {

        return eventSummaryService.getDailyNarrative(date);
    }


    @GetMapping("/ai")
    public ResponseEntity<?> getAISummary(
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                eventSummaryService.getDailyNarrativeAI(date)
        );
    }

    @GetMapping("/daily/pdf")
    public ResponseEntity<byte[]> downloadDailyPdf(
            @RequestParam LocalDate date) {

        byte[] pdf = pdfReportService.generateDailyReport(date);

        return ResponseEntity.ok()
                .header("Content-Disposition",
                        "attachment; filename=daily-summary-" + date + ".pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }

}
