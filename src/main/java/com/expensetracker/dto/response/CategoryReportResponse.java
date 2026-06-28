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
public class CategoryReportResponse {
    
    private String category;
    
    private BigDecimal totalAmount;
    
    private Long transactionCount;
    
    private BigDecimal averageAmount;
    
    private BigDecimal maxAmount;
    
    private BigDecimal percentageOfTotal;
}
