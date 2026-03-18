package com.anushka.finance.service;

import com.anushka.finance.dto.BudgetRequest;
import com.anushka.finance.dto.BudgetResponse;
import com.anushka.finance.exception.ResourceNotFoundException;
import com.anushka.finance.model.Budget;
import com.anushka.finance.model.TransactionType;
import com.anushka.finance.model.User;
import com.anushka.finance.repository.BudgetRepository;
import com.anushka.finance.repository.TransactionRepository;
import com.anushka.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public BudgetResponse createOrUpdate(String email, BudgetRequest request) {
        User user = getUser(email);

        Budget budget = budgetRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        user.getId(), request.getCategory(),
                        request.getMonth(), request.getYear())
                .orElse(Budget.builder().user(user).build());

        budget.setCategory(request.getCategory());
        budget.setLimitAmount(request.getLimitAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());

        return toResponse(user.getId(), budgetRepository.save(budget));
    }

    public List<BudgetResponse> getForMonth(String email, int month, int year) {
        User user = getUser(email);
        return budgetRepository
                .findByUserIdAndMonthAndYear(user.getId(), month, year)
                .stream()
                .map(b -> toResponse(user.getId(), b))
                .collect(Collectors.toList());
    }

    public BudgetResponse getById(String email, Long id) {
        User user = getUser(email);
        Budget b = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found: " + id));
        if (!b.getUser().getId().equals(user.getId()))
            throw new ResourceNotFoundException("Budget not found: " + id);
        return toResponse(user.getId(), b);
    }

    @Transactional
    public void delete(String email, Long id) {
        User user = getUser(email);
        Budget b = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found: " + id));
        if (!b.getUser().getId().equals(user.getId()))
            throw new ResourceNotFoundException("Budget not found: " + id);
        budgetRepository.delete(b);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private BudgetResponse toResponse(Long userId, Budget b) {
        BigDecimal spent = transactionRepository
                .sumAmountByUserAndMonthAndYearAndTypeAndCategory(
                        userId, b.getMonth(), b.getYear(),
                        TransactionType.EXPENSE, b.getCategory());

        if (spent == null) spent = BigDecimal.ZERO;

        BigDecimal remaining = b.getLimitAmount().subtract(spent);

        BudgetResponse r = new BudgetResponse();
        r.setId(b.getId());
        r.setCategory(b.getCategory());
        r.setLimitAmount(b.getLimitAmount());
        r.setSpent(spent);
        r.setRemaining(remaining);
        r.setOverspent(remaining.compareTo(BigDecimal.ZERO) < 0);
        r.setMonth(b.getMonth());
        r.setYear(b.getYear());
        return r;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
