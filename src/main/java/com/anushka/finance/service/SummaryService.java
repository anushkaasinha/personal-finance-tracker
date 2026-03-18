package com.anushka.finance.service;

import com.anushka.finance.dto.BudgetAlert;
import com.anushka.finance.dto.MonthlySummaryResponse;
import com.anushka.finance.model.Budget;
import com.anushka.finance.model.Transaction;
import com.anushka.finance.model.TransactionType;
import com.anushka.finance.model.User;
import com.anushka.finance.repository.BudgetRepository;
import com.anushka.finance.repository.TransactionRepository;
import com.anushka.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    public MonthlySummaryResponse getSummary(String email, int month, int year) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        List<Transaction> allTx = transactionRepository
                .findByUserIdAndDateMonthAndDateYear(user.getId(), month, year);

        // Total income and expenses
        BigDecimal totalIncome = allTx.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = allTx.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal savings = totalIncome.subtract(totalExpenses);

        // Savings rate (savings / income * 100), guard divide-by-zero
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = savings
                    .divide(totalIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Expense breakdown by category
        Map<String, BigDecimal> byCategory = allTx.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount, BigDecimal::add)));

        // Budget alerts
        List<Budget> budgets = budgetRepository
                .findByUserIdAndMonthAndYear(user.getId(), month, year);

        List<BudgetAlert> alerts = budgets.stream().map(b -> {
            BigDecimal spent = byCategory.getOrDefault(b.getCategory(), BigDecimal.ZERO);
            BudgetAlert alert = new BudgetAlert();
            alert.setCategory(b.getCategory());
            alert.setLimit(b.getLimitAmount());
            alert.setSpent(spent);
            alert.setOverspent(spent.compareTo(b.getLimitAmount()) > 0);
            return alert;
        }).collect(Collectors.toList());

        MonthlySummaryResponse response = new MonthlySummaryResponse();
        response.setMonth(month);
        response.setYear(year);
        response.setTotalIncome(totalIncome);
        response.setTotalExpenses(totalExpenses);
        response.setSavings(savings);
        response.setSavingsRate(savingsRate);
        response.setExpensesByCategory(byCategory);
        response.setBudgetAlerts(alerts);

        return response;
    }
}
