package com.expensetracker.service;

import com.expensetracker.dto.request.*;
import com.expensetracker.dto.response.*;
import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.exception.*;
import com.expensetracker.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Expense Service
 * File: ExpenseService.java
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    
    // Create expense
    public ExpenseResponse createExpense(CreateExpenseRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Creating expense for user: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Expense expense = Expense.builder()
            .user(user)
            .description(request.getDescription())
            .amount(request.getAmount())
            .category(request.getCategory())
            .paymentMethod(request.getPaymentMethod())
            .expenseDate(LocalDate.parse(request.getExpenseDate()))
            .notes(request.getNotes())
            .receiptUrl(request.getReceiptUrl())
            .isRecurring(request.getIsRecurring())
            .recurringType(request.getRecurringType())
            .build();
        
        Expense savedExpense = expenseRepository.save(expense);
        return mapToExpenseResponse(savedExpense);
    }
    
    // Get expense by ID
    public ExpenseResponse getExpenseById(Long expenseId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Expense expense = expenseRepository.findById(expenseId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        if (!expense.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Not authorized to access this expense");
        }
        
        return mapToExpenseResponse(expense);
    }
    
    // Update expense
    public ExpenseResponse updateExpense(Long expenseId, UpdateExpenseRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Updating expense: {} for user: {}", expenseId, userId);
        
        Expense expense = expenseRepository.findById(expenseId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        if (!expense.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Not authorized");
        }
        
        if (request.getDescription() != null) expense.setDescription(request.getDescription());
        if (request.getAmount() != null) expense.setAmount(request.getAmount());
        if (request.getCategory() != null) expense.setCategory(request.getCategory());
        if (request.getPaymentMethod() != null) expense.setPaymentMethod(request.getPaymentMethod());
        if (request.getExpenseDate() != null) expense.setExpenseDate(LocalDate.parse(request.getExpenseDate()));
        if (request.getNotes() != null) expense.setNotes(request.getNotes());
        if (request.getReceiptUrl() != null) expense.setReceiptUrl(request.getReceiptUrl());
        
        Expense updatedExpense = expenseRepository.save(expense);
        return mapToExpenseResponse(updatedExpense);
    }
    
    // Delete expense
    public ApiResponse<String> deleteExpense(Long expenseId) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting expense: {} for user: {}", expenseId, userId);
        
        Expense expense = expenseRepository.findById(expenseId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        if (!expense.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Not authorized");
        }
        
        expenseRepository.delete(expense);
        
        return ApiResponse.<String>builder()
            .success(true)
            .message("Expense deleted successfully")
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    // Get all expenses
    public PaginatedResponse<ExpenseResponse> getAllExpenses(
        int page, int size, String sortBy, String sortOrder) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<Expense> expensePage = expenseRepository.findByUserId(userId, pageable);
        
        return PaginatedResponse.<ExpenseResponse>builder()
            .content(expensePage.getContent().stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList()))
            .pageNumber(expensePage.getNumber())
            .pageSize(expensePage.getSize())
            .totalElements(expensePage.getTotalElements())
            .totalPages(expensePage.getTotalPages())
            .isLast(expensePage.isLast())
            .isFirst(expensePage.isFirst())
            .isEmpty(expensePage.isEmpty())
            .build();
    }
    
    // Search and filter expenses
    public PaginatedResponse<ExpenseResponse> searchExpenses(ExpenseFilterRequest filter) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        LocalDate startDate = filter.getStartDate() != null ? LocalDate.parse(filter.getStartDate()) : LocalDate.now().minusYears(10);
        LocalDate endDate = filter.getEndDate() != null ? LocalDate.parse(filter.getEndDate()) : LocalDate.now();
        
        Sort.Direction direction = "ASC".equalsIgnoreCase(filter.getSortOrder()) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), Sort.by(direction, filter.getSortBy()));
        
        Page<Expense> expensePage = expenseRepository.findByFilters(
            userId,
            filter.getCategory(),
            filter.getPaymentMethod(),
            startDate,
            endDate,
            pageable
        );
        
        return PaginatedResponse.<ExpenseResponse>builder()
            .content(expensePage.getContent().stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList()))
            .pageNumber(expensePage.getNumber())
            .pageSize(expensePage.getSize())
            .totalElements(expensePage.getTotalElements())
            .totalPages(expensePage.getTotalPages())
            .isLast(expensePage.isLast())
            .isFirst(expensePage.isFirst())
            .isEmpty(expensePage.isEmpty())
            .build();
    }
    
    // Dashboard statistics
    public DashboardStatsResponse getDashboardStats() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        BigDecimal totalExpenses = expenseRepository.getTotalSpending(userId);
        
        YearMonth currentMonth = YearMonth.now();
        BigDecimal monthlyExpenses = expenseRepository.getMonthlySpending(
            userId, currentMonth.getYear(), currentMonth.getMonthValue());
        
        BigDecimal largestExpense = expenseRepository.getMaxExpense(userId);
        BigDecimal averageExpense = expenseRepository.getAverageExpense(userId);
        
        String topCategory = expenseRepository.getTopCategory(userId);
        
        long cashCount = expenseRepository.countByPaymentMethod(userId, "Cash");
        long cardCount = expenseRepository.countByPaymentMethod(userId, "Debit Card")
                        + expenseRepository.countByPaymentMethod(userId, "Credit Card");
        long upiCount = expenseRepository.countByPaymentMethod(userId, "UPI");
        
        long totalTransactions = expenseRepository.countByUserId(userId);
        
        return DashboardStatsResponse.builder()
            .totalExpenses(totalExpenses)
            .monthlyExpenses(monthlyExpenses)
            .largestExpense(largestExpense)
            .averageExpense(averageExpense)
            .topCategory(topCategory != null ? topCategory : "N/A")
            .cashCount(cashCount)
            .cardCount(cardCount)
            .upiCount(upiCount)
            .totalTransactions(totalTransactions)
            .currentMonth(currentMonth.toString())
            .build();
    }
    
    // Helper method
    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        return ExpenseResponse.builder()
            .id(expense.getId())
            .description(expense.getDescription())
            .amount(expense.getAmount())
            .category(expense.getCategory())
            .paymentMethod(expense.getPaymentMethod())
            .expenseDate(expense.getExpenseDate())
            .notes(expense.getNotes())
            .receiptUrl(expense.getReceiptUrl())
            .isRecurring(expense.getIsRecurring())
            .recurringType(expense.getRecurringType())
            .createdAt(expense.getCreatedAt())
            .updatedAt(expense.getUpdatedAt())
            .build();
    }
}
