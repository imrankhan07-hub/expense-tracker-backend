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
public class DashboardStatsResponse {
    
    private BigDecimal totalExpenses;
    
    private BigDecimal monthlyExpenses;
    
    private BigDecimal largestExpense;
    
    private BigDecimal averageExpense;
    
    private String topCategory;
    
    private Long cashCount;
    
    private Long cardCount;
    
    private Long upiCount;
    
    private Long totalTransactions;
    
    private String currentMonth;
}
