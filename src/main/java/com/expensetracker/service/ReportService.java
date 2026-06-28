package com.expensetracker.service;

import com.expensetracker.dto.response.*;
import com.expensetracker.repository.*;
import com.expensetracker.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {
    
    private final ExpenseRepository expenseRepository;
    
    // Monthly Report
    public MonthlyReportResponse getMonthlyReport(int year, int month) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Generating monthly report for user: {} - {}-{}", userId, year, month);
        
        BigDecimal totalExpenses = expenseRepository.getMonthlySpending(userId, year, month);
        BigDecimal averageExpense = expenseRepository.getAverageExpense(userId);
        BigDecimal maxExpense = expenseRepository.getMaxExpense(userId);
        
        List<Object[]> categoryData = expenseRepository.getMonthlySummary(userId, year, month);
        Map<String, BigDecimal> categoryBreakdown = new HashMap<>();
        Map<String, Long> paymentMethodBreakdown = new HashMap<>();
        
        for (Object[] row : categoryData) {
            String category = (String) row[0];
            Long count = ((Number) row[3]).longValue();
            BigDecimal amount = ((Number) row[4]) instanceof BigDecimal ? 
                (BigDecimal) row[4] : new BigDecimal(row[4].toString());
            
            categoryBreakdown.put(category, amount);
        }
        
        return MonthlyReportResponse.builder()
            .month(YearMonth.of(year, month).toString())
            .totalExpenses(totalExpenses)
            .transactionCount(expenseRepository.countByUserId(userId))
            .averageExpense(averageExpense)
            .maxExpense(maxExpense)
            .categoryBreakdown(categoryBreakdown)
            .paymentMethodBreakdown(paymentMethodBreakdown)
            .build();
    }
    
    // Category Report
    public List<CategoryReportResponse> getCategoryReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Generating category report for user: {}", userId);
        
        BigDecimal totalSpending = expenseRepository.getTotalSpending(userId);
        
        List<Object[]> categoryData = expenseRepository.getCategoryBreakdown(userId);
        
        return categoryData.stream()
            .map(row -> {
                String category = (String) row[0];
                Long count = ((Number) row[1]).longValue();
                BigDecimal amount = row[2] instanceof BigDecimal ? 
                    (BigDecimal) row[2] : new BigDecimal(row[2].toString());
                
                BigDecimal percentage = totalSpending.compareTo(BigDecimal.ZERO) > 0 ?
                    amount.multiply(new BigDecimal(100)).divide(totalSpending, 2, java.math.RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
                
                return CategoryReportResponse.builder()
                    .category(category)
                    .totalAmount(amount)
                    .transactionCount(count)
                    .averageAmount(amount.divide(new BigDecimal(count), 2, java.math.RoundingMode.HALF_UP))
                    .percentageOfTotal(percentage)
                    .build();
            })
            .collect(Collectors.toList());
    }
    
    // Summary Report
    public ApiResponse<MonthlyReportResponse> getSummaryReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        YearMonth currentMonth = YearMonth.now();
        MonthlyReportResponse report = getMonthlyReport(currentMonth.getYear(), currentMonth.getMonthValue());
        
        return ApiResponse.<MonthlyReportResponse>builder()
            .success(true)
            .message("Summary report generated")
            .data(report)
            .timestamp(java.time.LocalDateTime.now())
            .build();
    }
}
