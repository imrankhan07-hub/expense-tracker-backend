package com.expensetracker.repository;

import com.expensetracker.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

/**
 * Expense Repository
 * File: ExpenseRepository.java
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    // Find by user
    List<Expense> findByUserId(Long userId);
    
    Page<Expense> findByUserId(Long userId, Pageable pageable);
    
    // Find by date range
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.expenseDate BETWEEN :startDate AND :endDate ORDER BY e.expenseDate DESC")
    List<Expense> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    // Find by category
    List<Expense> findByUserIdAndCategory(Long userId, String category);
    
    // Find by payment method
    List<Expense> findByUserIdAndPaymentMethod(Long userId, String paymentMethod);
    
    // Find with filters
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND (:category IS NULL OR e.category = :category) AND (:paymentMethod IS NULL OR e.paymentMethod = :paymentMethod) AND e.expenseDate BETWEEN :startDate AND :endDate ORDER BY e.expenseDate DESC")
    Page<Expense> findByFilters(
        @Param("userId") Long userId,
        @Param("category") String category,
        @Param("paymentMethod") String paymentMethod,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    // Search by description
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.expenseDate DESC")
    Page<Expense> searchByDescription(
        @Param("userId") Long userId,
        @Param("keyword") String keyword,
        Pageable pageable
    );
    
    // Statistics queries
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal getTotalSpending(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND YEAR(e.expenseDate) = :year AND MONTH(e.expenseDate) = :month")
    BigDecimal getMonthlySpending(
        @Param("userId") Long userId,
        @Param("year") int year,
        @Param("month") int month
    );
    
    @Query("SELECT COALESCE(MAX(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal getMaxExpense(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(AVG(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal getAverageExpense(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(MIN(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal getMinExpense(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    // Category breakdown
    @Query("SELECT e.category, COUNT(e), SUM(e.amount) FROM Expense e WHERE e.user.id = :userId GROUP BY e.category ORDER BY SUM(e.amount) DESC")
    List<Object[]> getCategoryBreakdown(@Param("userId") Long userId);
    
    // Top category
    @Query(value = "SELECT category FROM expenses WHERE user_id = :userId GROUP BY category ORDER BY SUM(amount) DESC LIMIT 1", nativeQuery = true)
    String getTopCategory(@Param("userId") Long userId);
    
    // Payment method breakdown
    @Query("SELECT e.paymentMethod, COUNT(e), SUM(e.amount) FROM Expense e WHERE e.user.id = :userId GROUP BY e.paymentMethod")
    List<Object[]> getPaymentMethodBreakdown(@Param("userId") Long userId);
    
    // Count by payment method
    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.paymentMethod = :paymentMethod")
    long countByPaymentMethod(@Param("userId") Long userId, @Param("paymentMethod") String paymentMethod);
    
    // Monthly summary
    @Query("SELECT e.category, YEAR(e.expenseDate), MONTH(e.expenseDate), COUNT(e), SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND YEAR(e.expenseDate) = :year AND MONTH(e.expenseDate) = :month GROUP BY e.category")
    List<Object[]> getMonthlySummary(
        @Param("userId") Long userId,
        @Param("year") int year,
        @Param("month") int month
    );
    
    // Delete by user (for data cleanup)
    void deleteByUserId(Long userId);
}
