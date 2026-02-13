package com.example.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PdfReportService {

    private final EventSummaryService eventSummaryService;

    public byte[] generateDailyReport(LocalDate date) {

        try {
            Map<String, Object> summary =
                    eventSummaryService.getDailySummary(date);

            Map<String, Object> aiNarrative =
                    eventSummaryService.getDailyNarrativeAI(date);

            long totalEvents = ((Number) summary.get("totalEvents")).longValue();

            Map<Integer, Long> hourlyEvents =
                    (Map<Integer, Long>) summary.get("hourlyEvents");

            // Safe extraction from Map<String, Object>
            String riskLevel = aiNarrative.get("riskLevel") != null
                    ? aiNarrative.get("riskLevel").toString()
                    : "Not Available";

            String narrativeText = aiNarrative.get("summary") != null
                    ? aiNarrative.get("summary").toString()
                    : "No summary available.";


            // PDF Setup

            Document document = new Document(PageSize.A4);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, outputStream);

            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            //  Title

            Paragraph title = new Paragraph("Daily CCTV Event Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(Chunk.NEWLINE);


            // Basic Info

            document.add(new Paragraph("Date: " + date, bodyFont));
            document.add(new Paragraph("Total Events: " + totalEvents, bodyFont));
            document.add(new Paragraph("Risk Level: " + riskLevel, bodyFont));

            document.add(Chunk.NEWLINE);

            //  Hourly Distribution Table

            document.add(new Paragraph("Hourly Distribution", sectionFont));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(60);
            table.setSpacingBefore(10f);

            table.addCell(createHeaderCell("Hour"));
            table.addCell(createHeaderCell("Events"));

            if (hourlyEvents != null && !hourlyEvents.isEmpty()) {
                hourlyEvents.forEach((hour, count) -> {
                    table.addCell(hour + ":00");
                    table.addCell(String.valueOf(count));
                });
            } else {
                table.addCell("No Data");
                table.addCell("-");
            }

            document.add(table);

            document.add(Chunk.NEWLINE);

            // AI Narrative Section

            document.add(new Paragraph("AI Summary", sectionFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph(narrativeText, bodyFont));

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }

    private PdfPCell createHeaderCell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }
}
