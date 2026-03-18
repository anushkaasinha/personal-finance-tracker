package com.anushka.finance.controller;

import com.anushka.finance.dto.MonthlySummaryResponse;
import com.anushka.finance.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    // GET /api/summary?month=6&year=2025
    @GetMapping
    public ResponseEntity<MonthlySummaryResponse> getSummary(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(
                summaryService.getSummary(userDetails.getUsername(), month, year));
    }
}
