package com.daniel.asystent_finansowy.service;


import com.daniel.asystent_finansowy.dto.BudgetDto;
import com.daniel.asystent_finansowy.entity.Budget;
import com.daniel.asystent_finansowy.entity.Transaction;
import com.daniel.asystent_finansowy.entity.User;
import com.daniel.asystent_finansowy.repository.BudgetRepository;
import com.daniel.asystent_finansowy.repository.GoalRepository;
import com.daniel.asystent_finansowy.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final GoalRepository goalRepository;

    public BudgetService(BudgetRepository budgetRepository, UserRepository userRepository, GoalRepository goalRepository) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.goalRepository = goalRepository;
    }

    public List<BudgetDto> getAllUserBudgets(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono uzytkownika"));


        List<Budget> budgets = budgetRepository.findByUserId(user.getId());


        return budgets.stream()
                .map(budget -> new BudgetDto(
                        budget.getId(),
                        budget.getName(),
                        budget.getBalance()
                ))
                .collect(Collectors.toList());
    }

    public BudgetDto createNewBudget(BudgetDto budgetDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono uzytkownika"));

        Budget budget = new Budget();
        budget.setName(budgetDto.getName());
        budget.setBalance(budgetDto.getBalance());
        budget.setUser(user);

        Budget savedBudget = budgetRepository.save(budget);

        return new BudgetDto(savedBudget.getId(), savedBudget.getName(), savedBudget.getBalance());
    }

    @Transactional
    public void deleteBudget(Long budgetId, String username) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono budżetu"));

        List<Transaction> goalTransactions = budget.getTransactions().stream()
                .filter(t -> t.getTitle().startsWith("Wpłata na cel: "))
                .collect(Collectors.toList());

        for (Transaction t : goalTransactions) {
            String goalName = t.getTitle().replace("Wpłata na cel: ", "");

            goalRepository.findAll().stream()
                    .filter(g -> g.getUser().getUsername().equals(username) && g.getName().equals(goalName))
                    .findFirst()
                    .ifPresent(goal -> {
                        double amountToSubtract = t.getAmount().abs().doubleValue();

                        double newCurrentAmount = Math.max(0.0, goal.getCurrentAmount() - amountToSubtract);
                        goal.setCurrentAmount(newCurrentAmount);

                        goalRepository.save(goal);
                    });
        }

        budgetRepository.delete(budget);
    }

    public BudgetDto updateBudget(Long budgetId,  BudgetDto budgetDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono uzytkownika"));

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Odmowa dostępu: To nie jest Twój budżet!");
        }
        budget.setName(budgetDto.getName());
        budget.setBalance(budgetDto.getBalance());


        Budget updatedBudget = budgetRepository.save(budget);

        return new BudgetDto(updatedBudget.getId(), updatedBudget.getName(), updatedBudget.getBalance());


    }



}
