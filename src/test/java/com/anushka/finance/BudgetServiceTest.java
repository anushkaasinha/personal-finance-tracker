package com.anushka.finance;

import com.anushka.finance.dto.BudgetRequest;
import com.anushka.finance.dto.BudgetResponse;
import com.anushka.finance.exception.ResourceNotFoundException;
import com.anushka.finance.model.*;
import com.anushka.finance.repository.*;
import com.anushka.finance.service.BudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock private BudgetRepository budgetRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private BudgetService budgetService;

    private User user;
    private Budget budget;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L).name("Anushka").email("anushka@test.com").password("encoded").build();

        budget = Budget.builder()
                .id(1L).category("Food").limitAmount(new BigDecimal("5000"))
                .month(6).year(2025).user(user).build();
    }

    @Test
    void createOrUpdate_shouldCreateNewBudget() {
        BudgetRequest req = new BudgetRequest();
        req.setCategory("Food");
        req.setLimitAmount(new BigDecimal("5000"));
        req.setMonth(6);
        req.setYear(2025);

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(budgetRepository.findByUserIdAndCategoryAndMonthAndYear(1L, "Food", 6, 2025))
                .thenReturn(Optional.empty());
        when(budgetRepository.save(any(Budget.class))).thenReturn(budget);
        when(transactionRepository.sumAmountByUserAndMonthAndYearAndTypeAndCategory(
                anyLong(), anyInt(), anyInt(), any(), anyString()))
                .thenReturn(new BigDecimal("2000"));

        BudgetResponse response = budgetService.createOrUpdate("anushka@test.com", req);

        assertThat(response.getCategory()).isEqualTo("Food");
        assertThat(response.getLimitAmount()).isEqualByComparingTo("5000");
        assertThat(response.getSpent()).isEqualByComparingTo("2000");
        assertThat(response.isOverspent()).isFalse();
    }

    @Test
    void createOrUpdate_shouldDetectOverspend() {
        BudgetRequest req = new BudgetRequest();
        req.setCategory("Food");
        req.setLimitAmount(new BigDecimal("1000"));
        req.setMonth(6);
        req.setYear(2025);

        Budget overspentBudget = Budget.builder()
                .id(1L).category("Food").limitAmount(new BigDecimal("1000"))
                .month(6).year(2025).user(user).build();

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(budgetRepository.findByUserIdAndCategoryAndMonthAndYear(1L, "Food", 6, 2025))
                .thenReturn(Optional.empty());
        when(budgetRepository.save(any(Budget.class))).thenReturn(overspentBudget);
        when(transactionRepository.sumAmountByUserAndMonthAndYearAndTypeAndCategory(
                anyLong(), anyInt(), anyInt(), any(), anyString()))
                .thenReturn(new BigDecimal("3000"));

        BudgetResponse response = budgetService.createOrUpdate("anushka@test.com", req);

        assertThat(response.isOverspent()).isTrue();
        assertThat(response.getRemaining()).isNegative();
    }

    @Test
    void delete_shouldThrowWhenBudgetNotFound() {
        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(budgetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.delete("anushka@test.com", 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
