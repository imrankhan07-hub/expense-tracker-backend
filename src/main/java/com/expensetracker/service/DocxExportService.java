package com.expensetracker.service;

import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocxExportService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    public ByteArrayOutputStream generateExpensesDocx(LocalDate startDate, LocalDate endDate) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Generating DOCX for user: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (XWPFDocument document = new XWPFDocument()) {
            
            // Title
            XWPFParagraph titleParagraph = document.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText("Expense Report");
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            
            // User Info
            document.createParagraph().createRun().setText(" ");
            document.createParagraph().createRun().setText("User: " + user.getFullName());
            document.createParagraph().createRun().setText("Email: " + user.getEmail());
            document.createParagraph().createRun().setText("Generated: " + LocalDateTime.now());
            document.createParagraph().createRun().setText("Period: " + startDate + " to " + endDate);
            document.createParagraph().createRun().setText(" ");
            
            // Table
            XWPFTable table = document.createTable(1, 5);
            XWPFTableRow headerRow = table.getRow(0);
            headerRow.getCell(0).setText("Date");
            headerRow.getCell(1).setText("Description");
            headerRow.getCell(2).setText("Category");
            headerRow.getCell(3).setText("Amount");
            headerRow.getCell(4).setText("Method");
            
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (Expense expense : expenses) {
                XWPFTableRow row = table.createRow();
                row.getCell(0).setText(expense.getExpenseDate().toString());
                row.getCell(1).setText(expense.getDescription());
                row.getCell(2).setText(expense.getCategory());
                row.getCell(3).setText("₹" + expense.getAmount());
                row.getCell(4).setText(expense.getPaymentMethod());
                total = total.add(expense.getAmount());
            }
            
            // Total
            document.createParagraph().createRun().setText(" ");
            XWPFParagraph totalParagraph = document.createParagraph();
            totalParagraph.setAlignment(ParagraphAlignment.RIGHT);
            XWPFRun totalRun = totalParagraph.createRun();
            totalRun.setText("Total: ₹" + total);
            totalRun.setBold(true);
            
            document.write(baos);
            
        } catch (Exception e) {
            log.error("Error generating DOCX", e);
            throw new RuntimeException("Error generating DOCX: " + e.getMessage());
        }
        
        return baos;
    }
}
