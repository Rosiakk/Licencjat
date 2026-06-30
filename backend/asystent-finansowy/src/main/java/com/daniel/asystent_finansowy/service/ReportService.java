package com.daniel.asystent_finansowy.service;

import com.daniel.asystent_finansowy.dto.MonthlyReportDto;
import com.daniel.asystent_finansowy.entity.Budget;
import com.daniel.asystent_finansowy.entity.Transaction;
import com.daniel.asystent_finansowy.entity.User;
import com.daniel.asystent_finansowy.repository.BudgetRepository;
import com.daniel.asystent_finansowy.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    public ReportService(BudgetRepository budgetRepository, UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<MonthlyReportDto> getMonthlyExpensesReport(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        List<Budget> userBudgets = budgetRepository.findByUserId(user.getId());
        List<Transaction> allTransactions = new ArrayList<>();
        for (Budget budget : userBudgets) {
            if (budget.getTransactions() != null) {
                allTransactions.addAll(budget.getTransactions());
            }
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        Map<String, List<Transaction>> transactionsByMonth = allTransactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) < 0 || "EXPENSE".equalsIgnoreCase(t.getType()))
                .collect(Collectors.groupingBy(t -> t.getDate().format(formatter)));

        List<MonthlyReportDto> report = new ArrayList<>();

        for (Map.Entry<String, List<Transaction>> entry : transactionsByMonth.entrySet()) {
            String month = entry.getKey();
            List<Transaction> monthTransactions = entry.getValue();

            BigDecimal totalMonthExpense = BigDecimal.ZERO;
            Map<String, BigDecimal> categoryBreakdown = new HashMap<>();
            Map<String, String> categoryColors = new HashMap<>();

            for (Transaction t : monthTransactions) {
                BigDecimal absAmount = t.getAmount().abs();
                totalMonthExpense = totalMonthExpense.add(absAmount);

                String catName = (t.getCategory() != null) ? t.getCategory().getName() : "Inne";

                String catColor = (t.getCategory() != null && t.getCategory().getColor() != null)
                        ? t.getCategory().getColor()
                        : "#95a5a6";

                categoryBreakdown.put(catName, categoryBreakdown.getOrDefault(catName, BigDecimal.ZERO).add(absAmount));
                categoryColors.put(catName, catColor);
            }

            report.add(new MonthlyReportDto(month, totalMonthExpense, categoryBreakdown, categoryColors));
        }


        report.sort(Comparator.comparing(MonthlyReportDto::getMonthYear));
        return report;
    }
}