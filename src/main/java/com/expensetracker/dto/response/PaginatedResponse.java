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
public class PaginatedResponse<T> {
    
    private java.util.List<T> content;
    
    private int pageNumber;
    
    private int pageSize;
    
    private long totalElements;
    
    private int totalPages;
    
    private boolean isLast;
    
    private boolean isFirst;
    
    private boolean isEmpty;
}
