package com.expensetracker.dto.response;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyReportResponse {
    
    private String month;
    
    private BigDecimal totalExpenses;
    
    private Long transactionCount;
    
    private BigDecimal averageExpense;
    
    private BigDecimal maxExpense;
    
    private java.util.Map<String, BigDecimal> categoryBreakdown;
    
    private java.util.Map<String, Long> paymentMethodBreakdown;
}
