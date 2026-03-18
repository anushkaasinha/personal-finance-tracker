package com.anushka.finance.controller;

import com.anushka.finance.dto.BudgetRequest;
import com.anushka.finance.dto.BudgetResponse;
import com.anushka.finance.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    // POST /api/budgets  (creates or updates budget for a category+month+year)
    @PostMapping
    public ResponseEntity<BudgetResponse> createOrUpdate(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.createOrUpdate(userDetails.getUsername(), request));
    }

    // GET /api/budgets?month=6&year=2025
    @GetMapping
    public ResponseEntity<List<BudgetResponse>> getForMonth(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(
                budgetService.getForMonth(userDetails.getUsername(), month, year));
    }

    // GET /api/budgets/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BudgetResponse> getById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(budgetService.getById(userDetails.getUsername(), id));
    }

    // DELETE /api/budgets/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        budgetService.delete(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
