// src/main/java/com/example/eventflow/controller/AnalyticsController.java
package com.example.eventflow.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.eventflow.dto.EventAnalyticsDTO;
import com.example.eventflow.service.AnalyticsService;
import com.example.eventflow.service.ReportService;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final ReportService reportService;

    public AnalyticsController(AnalyticsService analyticsService, ReportService reportService) {
        this.analyticsService = analyticsService;
        this.reportService = reportService;
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<EventAnalyticsDTO> getEventAnalytics(@PathVariable Long eventId) {
        return ResponseEntity.ok(analyticsService.getEventAnalytics(eventId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<EventAnalyticsDTO>> getAllAnalytics() {
        return ResponseEntity.ok(analyticsService.getAllEventsAnalytics());
    }

    @GetMapping("/popular")
    public ResponseEntity<List<EventAnalyticsDTO>> getPopularEvents(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(analyticsService.getMostPopularEvents(limit));
    }

    @GetMapping("/report/pdf/{eventId}")
    public ResponseEntity<byte[]> downloadPDFReport(@PathVariable Long eventId) throws Exception {
        byte[] pdf = reportService.generateEventPDFReport(eventId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "event_report_" + eventId + ".pdf");

        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/report/excel/{eventId}")
    public ResponseEntity<byte[]> downloadExcelReport(@PathVariable Long eventId) throws Exception {
        byte[] excel = reportService.generateEventExcelReport(eventId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "event_report_" + eventId + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }
}