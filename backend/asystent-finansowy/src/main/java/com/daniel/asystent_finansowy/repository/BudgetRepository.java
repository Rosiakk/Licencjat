package com.daniel.asystent_finansowy.repository;

import com.daniel.asystent_finansowy.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    public List<Budget> findByUserId(Long userId);
    public Optional<Budget> findById(Long budgetId);
}
