package com.daniel.asystent_finansowy.service;

import com.daniel.asystent_finansowy.dto.GoalDto;
import com.daniel.asystent_finansowy.entity.*;
import com.daniel.asystent_finansowy.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public GoalService(GoalRepository goalRepository, UserRepository userRepository,
                       BudgetRepository budgetRepository, TransactionRepository transactionRepository, CategoryRepository categoryRepository) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<GoalDto> getUsersGoals(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        return goalRepository.findByUserId(user.getId()).stream()
                .map(g -> new GoalDto(g.getId(), g.getName(), g.getTargetAmount(), g.getCurrentAmount(), g.getDeadline()))
                .collect(Collectors.toList());
    }

    public GoalDto createGoal(GoalDto goalDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        Goal goal = new Goal(goalDto.getName(), goalDto.getTargetAmount(), 0.0, goalDto.getDeadline(), user);
        Goal saved = goalRepository.save(goal);

        return new GoalDto(saved.getId(), saved.getName(), saved.getTargetAmount(), saved.getCurrentAmount(), saved.getDeadline());
    }



    @Transactional
    public GoalDto addFundsToGoal(Long goalId, Long budgetId, Double amountToAdd, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono celu"));

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono budżetu"));

        if (!goal.getUser().getId().equals(user.getId()) || !budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Odmowa dostępu");
        }

        goal.setCurrentAmount(goal.getCurrentAmount() + amountToAdd);
        Goal updatedGoal = goalRepository.save(goal);

        String defaultCategoryName = "Cele oszczędnościowe";

        Category goalCategory = categoryRepository.findAll().stream()
                .filter(c -> c.getUser().getId().equals(user.getId()) && c.getName().equals(defaultCategoryName))
                .findFirst()
                .orElseGet(() -> {
                    Category newCat = new Category();
                    newCat.setName(defaultCategoryName);
                    newCat.setColor("#2ecc71");
                    newCat.setUser(user);
                    return categoryRepository.save(newCat);
                });

        java.math.BigDecimal amountDecimal = java.math.BigDecimal.valueOf(Math.abs(amountToAdd));
        if (budget.getBalance().compareTo(amountDecimal) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Niewystarczające środki! Masz tylko " + budget.getBalance() + " PLN w tym budżecie.");
        }

        Transaction transaction = new Transaction();
        transaction.setTitle("Wpłata na cel: " + goal.getName());
        transaction.setAmount(amountDecimal.negate());
        transaction.setDate(LocalDate.now());
        transaction.setType("EXPENSE");
        transaction.setBudget(budget);

        transaction.setCategory(goalCategory);

        transactionRepository.save(transaction);

        budget.setBalance(budget.getBalance().subtract(amountDecimal));
        budgetRepository.save(budget);

        return new GoalDto(updatedGoal.getId(), updatedGoal.getName(), updatedGoal.getTargetAmount(), updatedGoal.getCurrentAmount(), updatedGoal.getDeadline());
    }

    public void deleteGoal(Long goalId, String username) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono celu"));
        goalRepository.delete(goal);
    }
}