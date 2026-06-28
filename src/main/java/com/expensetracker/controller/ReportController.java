package com.expensetracker.controller;

import com.expensetracker.dto.response.*;
import com.expensetracker.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Report Controller
 * File: ReportController.java
 */
@RestController
@RequestMapping("/reports")
@Tag(name = "Report", description = "Report generation endpoints")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("isAuthenticated()")
public class ReportController {
    
    private final ReportService reportService;
    
    @GetMapping("/monthly")
    @Operation(summary = "Get monthly report")
    public ResponseEntity<MonthlyReportResponse> getMonthlyReport(
        @RequestParam int year,
        @RequestParam int month) {
        
        MonthlyReportResponse response = reportService.getMonthlyReport(year, month);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/category")
    @Operation(summary = "Get category report")
    public ResponseEntity<List<CategoryReportResponse>> getCategoryReport() {
        List<CategoryReportResponse> response = reportService.getCategoryReport();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/summary")
    @Operation(summary = "Get summary report")
    public ResponseEntity<ApiResponse<MonthlyReportResponse>> getSummaryReport() {
        ApiResponse<MonthlyReportResponse> response = reportService.getSummaryReport();
        return ResponseEntity.ok(response);
    }
}
