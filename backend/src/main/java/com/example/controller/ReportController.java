package com.example.controller;

import com.example.service.PdfReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class ReportController {

    private final PdfReportService pdfReportService;

    @GetMapping("/api/summary/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @RequestParam LocalDate date
    ) {

        byte[] pdf = pdfReportService.generateDailyReport(date);

        return ResponseEntity
                .ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=daily-report-" + date + ".pdf"
                )
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
}
