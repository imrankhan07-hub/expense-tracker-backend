package com.expensetracker.service;

import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.SecurityUtils;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PdfExportService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    @Value("${app.pdf.page-size:A4}")
    private String pageSize;
    
    public ByteArrayOutputStream generateExpensesPdf(LocalDate startDate, LocalDate endDate) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Generating PDF for user: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            
            document.open();
            
            // Title
            Paragraph title = new Paragraph("Expense Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            
            // User Info
            document.add(new Paragraph(" "));
            document.add(new Paragraph("User: " + user.getFullName()));
            document.add(new Paragraph("Email: " + user.getEmail()));
            document.add(new Paragraph("Generated: " + LocalDateTime.now()));
            document.add(new Paragraph("Period: " + startDate + " to " + endDate));
            document.add(new Paragraph(" "));
            
            // Expenses Table
            PdfPTable table = new PdfPTable(5);
            table.addCell("Date");
            table.addCell("Description");
            table.addCell("Category");
            table.addCell("Amount");
            table.addCell("Method");
            
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (Expense expense : expenses) {
                table.addCell(expense.getExpenseDate().toString());
                table.addCell(expense.getDescription());
                table.addCell(expense.getCategory());
                table.addCell("₹" + expense.getAmount());
                table.addCell(expense.getPaymentMethod());
                total = total.add(expense.getAmount());
            }
            
            document.add(table);
            
            // Total
            document.add(new Paragraph(" "));
            Paragraph totalParagraph = new Paragraph("Total: ₹" + total, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            totalParagraph.setAlignment(Element.ALIGN_RIGHT);
            document.add(totalParagraph);
            
            document.close();
            
        } catch (DocumentException e) {
            log.error("Error generating PDF", e);
            throw new RuntimeException("Error generating PDF: " + e.getMessage());
        }
        
        return baos;
    }
}
