package com.expensetracker.controller;

import com.expensetracker.dto.request.*;
import com.expensetracker.dto.response.*;
import com.expensetracker.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Expense Controller
 * File: ExpenseController.java
 */
@RestController
@RequestMapping("/expenses")
@Tag(name = "Expense", description = "Expense management endpoints")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("isAuthenticated()")
public class ExpenseController {
    
    private final ExpenseService expenseService;
    
    @PostMapping
    @Operation(summary = "Create new expense")
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody CreateExpenseRequest request) {
        ExpenseResponse response = expenseService.createExpense(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID")
    public ResponseEntity<ExpenseResponse> getExpense(@PathVariable Long id) {
        ExpenseResponse response = expenseService.getExpenseById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all expenses")
    public ResponseEntity<PaginatedResponse<ExpenseResponse>> getAllExpenses(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "expenseDate") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortOrder) {
        
        PaginatedResponse<ExpenseResponse> response = expenseService.getAllExpenses(page, size, sortBy, sortOrder);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search and filter expenses")
    public ResponseEntity<PaginatedResponse<ExpenseResponse>> searchExpenses(
        @Valid ExpenseFilterRequest filter) {
        
        PaginatedResponse<ExpenseResponse> response = expenseService.searchExpenses(filter);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update expense")
    public ResponseEntity<ExpenseResponse> updateExpense(
        @PathVariable Long id,
        @Valid @RequestBody UpdateExpenseRequest request) {
        
        ExpenseResponse response = expenseService.updateExpense(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense")
    public ResponseEntity<ApiResponse<String>> deleteExpense(@PathVariable Long id) {
        ApiResponse<String> response = expenseService.deleteExpense(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats() {
        DashboardStatsResponse response = expenseService.getDashboardStats();
        return ResponseEntity.ok(response);
    }
}
