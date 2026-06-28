package com.expensetracker.controller;

import com.expensetracker.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

/**
 * Export Controller
 * File: ExportController.java
 */
@RestController
@RequestMapping("/export")
@Tag(name = "Export", description = "Export data endpoints")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("isAuthenticated()")
public class ExportController {
    
    private final PdfExportService pdfExportService;
    private final DocxExportService docxExportService;
    private final CsvExportService csvExportService;
    
    @GetMapping("/pdf")
    @Operation(summary = "Export expenses as PDF")
    public ResponseEntity<byte[]> exportPdf(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        ByteArrayOutputStream baos = pdfExportService.generateExpensesPdf(startDate, endDate);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expenses.pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(baos.toByteArray());
    }
    
    @GetMapping("/docx")
    @Operation(summary = "Export expenses as DOCX")
    public ResponseEntity<byte[]> exportDocx(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        ByteArrayOutputStream baos = docxExportService.generateExpensesDocx(startDate, endDate);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expenses.docx\"")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
            .body(baos.toByteArray());
    }
    
    @GetMapping("/csv")
    @Operation(summary = "Export expenses as CSV")
    public ResponseEntity<byte[]> exportCsv(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        ByteArrayOutputStream baos = csvExportService.generateExpensesCsv(startDate, endDate);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expenses.csv\"")
            .contentType(MediaType.TEXT_PLAIN)
            .body(baos.toByteArray());
    }
}