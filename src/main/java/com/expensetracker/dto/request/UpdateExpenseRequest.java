package com.expensetracker.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateExpenseRequest {
    
    @Size(min = 2, max = 255, message = "Description must be between 2 and 255 characters")
    private String description;
    
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Amount is too large")
    private java.math.BigDecimal amount;
    
    private String category;
    
    private String paymentMethod;
    
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must be in YYYY-MM-DD format")
    private String expenseDate;
    
    private String notes;
    
    private String receiptUrl;
}
