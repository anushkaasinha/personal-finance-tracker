package com.anushka.finance.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetAlert {
    private String category;
    private BigDecimal limit;
    private BigDecimal spent;
    private boolean overspent;
}
