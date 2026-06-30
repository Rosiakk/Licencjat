package com.daniel.asystent_finansowy.dto;

import java.time.LocalDate;

public class GoalDto {
    private Long id;
    private String name;
    private Double targetAmount;
    private Double currentAmount;
    private LocalDate deadline;

    public GoalDto() {}

    public GoalDto(Long id, String name, Double targetAmount, Double currentAmount, LocalDate deadline) {
        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.deadline = deadline;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(Double targetAmount) { this.targetAmount = targetAmount; }
    public Double getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(Double currentAmount) { this.currentAmount = currentAmount; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
}