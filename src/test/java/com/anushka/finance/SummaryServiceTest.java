package com.anushka.finance;

import com.anushka.finance.dto.MonthlySummaryResponse;
import com.anushka.finance.model.*;
import com.anushka.finance.repository.*;
import com.anushka.finance.service.SummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SummaryServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private BudgetRepository budgetRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private SummaryService summaryService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L).name("Anushka").email("anushka@test.com").password("encoded").build();
    }

    @Test
    void getSummary_shouldCalculateSavingsCorrectly() {
        Transaction income = Transaction.builder()
                .id(1L).type(TransactionType.INCOME).category("Salary")
                .amount(new BigDecimal("50000")).date(LocalDate.of(2025, 6, 1)).user(user).build();

        Transaction expense = Transaction.builder()
                .id(2L).type(TransactionType.EXPENSE).category("Food")
                .amount(new BigDecimal("10000")).date(LocalDate.of(2025, 6, 10)).user(user).build();

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserIdAndDateMonthAndDateYear(1L, 6, 2025))
                .thenReturn(List.of(income, expense));
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 6, 2025))
                .thenReturn(Collections.emptyList());

        MonthlySummaryResponse summary = summaryService.getSummary("anushka@test.com", 6, 2025);

        assertThat(summary.getTotalIncome()).isEqualByComparingTo("50000");
        assertThat(summary.getTotalExpenses()).isEqualByComparingTo("10000");
        assertThat(summary.getSavings()).isEqualByComparingTo("40000");
        assertThat(summary.getSavingsRate()).isEqualByComparingTo("80.00");
    }

    @Test
    void getSummary_shouldFlagOverspentBudgets() {
        Transaction expense = Transaction.builder()
                .id(1L).type(TransactionType.EXPENSE).category("Food")
                .amount(new BigDecimal("8000")).date(LocalDate.of(2025, 6, 1)).user(user).build();

        Budget budget = Budget.builder()
                .id(1L).category("Food").limitAmount(new BigDecimal("5000"))
                .month(6).year(2025).user(user).build();

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserIdAndDateMonthAndDateYear(1L, 6, 2025))
                .thenReturn(List.of(expense));
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 6, 2025))
                .thenReturn(List.of(budget));

        MonthlySummaryResponse summary = summaryService.getSummary("anushka@test.com", 6, 2025);

        assertThat(summary.getBudgetAlerts()).hasSize(1);
        assertThat(summary.getBudgetAlerts().get(0).isOverspent()).isTrue();
        assertThat(summary.getBudgetAlerts().get(0).getCategory()).isEqualTo("Food");
    }

    @Test
    void getSummary_shouldReturnZeroSavingsRateWhenNoIncome() {
        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserIdAndDateMonthAndDateYear(1L, 6, 2025))
                .thenReturn(Collections.emptyList());
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 6, 2025))
                .thenReturn(Collections.emptyList());

        MonthlySummaryResponse summary = summaryService.getSummary("anushka@test.com", 6, 2025);

        assertThat(summary.getSavingsRate()).isEqualByComparingTo("0");
        assertThat(summary.getTotalIncome()).isEqualByComparingTo("0");
    }
}
