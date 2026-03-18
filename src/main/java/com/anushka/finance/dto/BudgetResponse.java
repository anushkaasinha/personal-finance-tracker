package com.anushka.finance.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetResponse {
    private Long id;
    private String category;
    private BigDecimal limitAmount;
    private BigDecimal spent;
    private BigDecimal remaining;
    private boolean overspent;
    private Integer month;
    private Integer year;
}
