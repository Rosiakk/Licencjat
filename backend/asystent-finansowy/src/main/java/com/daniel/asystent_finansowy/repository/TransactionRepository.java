package com.daniel.asystent_finansowy.repository;

import com.daniel.asystent_finansowy.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByBudgetId(Long budgetId);
    List<Transaction> findByCategoryId(Long categoryId);
    boolean existsByCategoryId(Long categoryId);


}


