// src/main/java/com/example/eventflow/service/ReportService.java
package com.example.eventflow.service;

import com.example.eventflow.dto.EventAnalyticsDTO;
import com.example.eventflow.model.Event;
import com.example.eventflow.model.Registration;
import com.example.eventflow.repository.EventRepository;
import com.example.eventflow.repository.RegistrationRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ReportService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final AnalyticsService analyticsService;

    public ReportService(EventRepository eventRepo,
            RegistrationRepository regRepo,
            AnalyticsService analyticsService) {
        this.eventRepository = eventRepo;
        this.registrationRepository = regRepo;
        this.analyticsService = analyticsService;
    }

    // Generate PDF Report for Event
    public byte[] generateEventPDFReport(Long eventId) throws Exception {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventAnalyticsDTO analytics = analyticsService.getEventAnalytics(eventId);
        List<Registration> registrations = registrationRepository.findByEventId(eventId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Title
        document.add(new Paragraph("Event Report: " + event.getName())
                .setBold().setFontSize(18));
        document.add(new Paragraph("Date: " + event.getEventDate().toString()));
        document.add(new Paragraph("Location: " + event.getLocation()));
        document.add(new Paragraph("\n"));

        // Analytics Summary
        document.add(new Paragraph("Analytics Summary").setBold().setFontSize(14));
        document.add(new Paragraph("Total Registrations: " + analytics.getTotalRegistrations()));
        document.add(new Paragraph("Attended: " + analytics.getAttendedCount()));
        document.add(new Paragraph("Attendance %: " +
                String.format("%.2f", analytics.getAttendancePercentage()) + "%"));
        document.add(new Paragraph("\n"));

        // Registration Table
        document.add(new Paragraph("Registrations").setBold().setFontSize(14));
        Table table = new Table(4);
        table.addHeaderCell("Name");
        table.addHeaderCell("Email");
        table.addHeaderCell("Registration Date");
        table.addHeaderCell("Attended");

        for (Registration reg : registrations) {
            table.addCell(reg.getParticipantName());
            table.addCell(reg.getParticipantEmail());
            table.addCell(reg.getRegistrationDate().toString());
            table.addCell(reg.getAttended() ? "Yes" : "No");
        }

        document.add(table);
        document.close();

        return baos.toByteArray();
    }

    // Generate Excel Report
    public byte[] generateEventExcelReport(Long eventId) throws Exception {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventAnalyticsDTO analytics = analyticsService.getEventAnalytics(eventId);
        List<Registration> registrations = registrationRepository.findByEventId(eventId);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Event Report");

        // Header Row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Event Name");
        headerRow.createCell(1).setCellValue(event.getName());

        Row dateRow = sheet.createRow(1);
        dateRow.createCell(0).setCellValue("Event Date");
        dateRow.createCell(1).setCellValue(event.getEventDate().toString());

        Row regRow = sheet.createRow(3);
        regRow.createCell(0).setCellValue("Total Registrations");
        regRow.createCell(1).setCellValue(analytics.getTotalRegistrations());

        Row attRow = sheet.createRow(4);
        attRow.createCell(0).setCellValue("Attendance %");
        attRow.createCell(1).setCellValue(
                String.format("%.2f%%", analytics.getAttendancePercentage()));

        // Table Header
        Row tableHeader = sheet.createRow(6);
        tableHeader.createCell(0).setCellValue("Name");
        tableHeader.createCell(1).setCellValue("Email");
        tableHeader.createCell(2).setCellValue("Registration Date");
        tableHeader.createCell(3).setCellValue("Attended");

        // Data Rows
        int rowNum = 7;
        for (Registration reg : registrations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reg.getParticipantName());
            row.createCell(1).setCellValue(reg.getParticipantEmail());
            row.createCell(2).setCellValue(reg.getRegistrationDate().toString());
            row.createCell(3).setCellValue(reg.getAttended() ? "Yes" : "No");
        }

        // Auto-size columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();

        return baos.toByteArray();
    }
}