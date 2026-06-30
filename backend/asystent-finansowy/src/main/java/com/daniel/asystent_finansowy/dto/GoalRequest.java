package com.daniel.asystent_finansowy.dto;

public class GoalRequest {
    private Double amount;
    private Long budgetId;

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public Long getBudgetId() { return budgetId; }
    public void setBudgetId(Long budgetId) { this.budgetId = budgetId; }
}