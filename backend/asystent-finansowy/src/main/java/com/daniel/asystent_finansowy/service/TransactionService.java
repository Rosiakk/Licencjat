package com.daniel.asystent_finansowy.service;

import com.daniel.asystent_finansowy.dto.TransactionDto;
import com.daniel.asystent_finansowy.entity.Budget;
import com.daniel.asystent_finansowy.entity.Category;
import com.daniel.asystent_finansowy.entity.Transaction;
import com.daniel.asystent_finansowy.repository.BudgetRepository;
import com.daniel.asystent_finansowy.repository.CategoryRepository;
import com.daniel.asystent_finansowy.repository.GoalRepository;
import com.daniel.asystent_finansowy.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final GoalRepository goalRepository;

    public TransactionService(TransactionRepository transactionRepository, BudgetRepository budgetRepository, CategoryRepository categoryRepository, GoalRepository goalRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.goalRepository = goalRepository;
    }

    public List<TransactionDto> getTransactionsByBudget(Long budgetId) {
        return transactionRepository.findByBudgetId(budgetId).stream()
                .map(t -> new TransactionDto(
                        t.getId(), t.getTitle(), t.getAmount(), t.getType(), t.getDate(),
                        t.getBudget().getId(), t.getCategory().getId(), t.getCategory().getName()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionDto addTransaction(TransactionDto dto, String username) {
        Budget budget = budgetRepository.findById(dto.getBudgetId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono budżetu"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono kategorii"));

        LocalDate transactionDate = dto.getDate() != null ? dto.getDate() : LocalDate.now();

        Transaction transaction = new Transaction(
                dto.getTitle(), dto.getAmount(), dto.getType(), transactionDate, budget
        );
        transaction.setCategory(category);


        if ("EXPENSE".equalsIgnoreCase(dto.getType())) {
            budget.setBalance(budget.getBalance().subtract(dto.getAmount()));
        } else if ("INCOME".equalsIgnoreCase(dto.getType())) {
            budget.setBalance(budget.getBalance().add(dto.getAmount()));
        }

        budgetRepository.save(budget);
        Transaction saved = transactionRepository.save(transaction);

        return new TransactionDto(
                saved.getId(), saved.getTitle(), saved.getAmount(), saved.getType(), saved.getDate(),
                budget.getId(), category.getId(), category.getName()
        );
    }

    @Transactional
    public void deleteTransaction(Long transactionId, String username) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono transakcji"));

        Budget budget = transaction.getBudget();

        if (transaction.getTitle() != null && transaction.getTitle().startsWith("Wpłata na cel: ")) {
            String goalName = transaction.getTitle().replace("Wpłata na cel: ", "");

            goalRepository.findAll().stream()
                    .filter(g -> g.getUser().getUsername().equals(username) && g.getName().equals(goalName))
                    .findFirst()
                    .ifPresent(goal -> {
                        double amountToSubtract = transaction.getAmount().abs().doubleValue();
                        goal.setCurrentAmount(Math.max(0.0, goal.getCurrentAmount() - amountToSubtract));
                        goalRepository.save(goal);
                    });
        }

        if (budget != null && transaction.getAmount() != null) {
            budget.setBalance(budget.getBalance().add(transaction.getAmount().abs()));
            budgetRepository.save(budget);
        }

        transactionRepository.delete(transaction);
    }


}