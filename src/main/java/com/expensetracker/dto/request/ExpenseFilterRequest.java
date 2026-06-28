package com.expensetracker.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseFilterRequest {
    
    private String startDate;
    
    private String endDate;
    
    private String category;
    
    private String paymentMethod;
    
    private String keyword;
    
    @Min(value = 0, message = "Page must be >= 0")
    @Builder.Default
    private Integer page = 0;
    
    @Min(value = 1, message = "Size must be >= 1")
    @Max(value = 100, message = "Size must be <= 100")
    @Builder.Default
    private Integer size = 10;
    
    @Builder.Default
    private String sortBy = "expenseDate";
    
    @Builder.Default
    private String sortOrder = "DESC";
}
