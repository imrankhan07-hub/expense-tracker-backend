package com.expensetracker.service;

import com.expensetracker.entity.Expense;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CsvExportService {
    
    private final ExpenseRepository expenseRepository;
    
    public ByteArrayOutputStream generateExpensesCsv(LocalDate startDate, LocalDate endDate) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Generating CSV for user: {}", userId);
        
        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (Writer writer = new OutputStreamWriter(baos);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("Date", "Description", "Category", "Amount", "Payment Method", "Notes"))) {
            
            for (Expense expense : expenses) {
                csvPrinter.printRecord(
                    expense.getExpenseDate(),
                    expense.getDescription(),
                    expense.getCategory(),
                    expense.getAmount(),
                    expense.getPaymentMethod(),
                    expense.getNotes()
                );
            }
            
            csvPrinter.flush();
            
        } catch (Exception e) {
            log.error("Error generating CSV", e);
            throw new RuntimeException("Error generating CSV: " + e.getMessage());
        }
        
        return baos;
    }
}
