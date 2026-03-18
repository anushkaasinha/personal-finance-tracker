package com.anushka.finance.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class MonthlySummaryResponse {
    private int month;
    private int year;
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal savings;
    private BigDecimal savingsRate;
    private Map<String, BigDecimal> expensesByCategory;
    private List<BudgetAlert> budgetAlerts;
}
