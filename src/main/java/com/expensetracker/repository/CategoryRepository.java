package com.expensetracker.repository;

import com.expensetracker.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Category Repository
 * File: CategoryRepository.java
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByUserIdAndName(Long userId, String name);
    
    List<Category> findByUserId(Long userId);
    
    @Query("SELECT c FROM Category c WHERE c.isDefault = true")
    List<Category> findDefaultCategories();
    
    @Query("SELECT DISTINCT c.name FROM Category c WHERE c.isDefault = true OR c.user.id = :userId ORDER BY c.name")
    List<String> findAllCategoryNames(@Param("userId") Long userId);
}
