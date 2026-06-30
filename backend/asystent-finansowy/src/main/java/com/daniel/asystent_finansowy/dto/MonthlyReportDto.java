package com.daniel.asystent_finansowy.dto;

import java.math.BigDecimal;
import java.util.Map;

public class MonthlyReportDto {
    private String monthYear;
    private BigDecimal totalExpense;
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, String> categoryColors;

    public MonthlyReportDto(String monthYear, BigDecimal totalExpense,
                            Map<String, BigDecimal> categoryBreakdown,
                            Map<String, String> categoryColors) {
        this.monthYear = monthYear;
        this.totalExpense = totalExpense;
        this.categoryBreakdown = categoryBreakdown;
        this.categoryColors = categoryColors;
    }

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }

    public BigDecimal getTotalExpense() { return totalExpense; }
    public void setTotalExpense(BigDecimal totalExpense) { this.totalExpense = totalExpense; }

    public Map<String, BigDecimal> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(Map<String, BigDecimal> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }

    public Map<String, String> getCategoryColors() { return categoryColors; }
    public void setCategoryColors(Map<String, String> categoryColors) { this.categoryColors = categoryColors; }
}