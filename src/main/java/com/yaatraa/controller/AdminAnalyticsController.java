package com.yaatraa.controller;

import com.yaatraa.model.CohortRetention;
import com.yaatraa.model.FunnelMetricsDaily;
import com.yaatraa.model.LtvMetrics;
import com.yaatraa.service.AdminAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@Tag(name = "Admin Analytics", description = "Platform analytics dashboard - funnels, cohorts, LTV")
public class AdminAnalyticsController {

    private final AdminAnalyticsService adminAnalyticsService;

    @GetMapping("/funnel")
    @Operation(summary = "Get funnel metrics by date range and region")
    public ResponseEntity<List<FunnelMetricsDaily>> getFunnelMetrics(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) String region) {
        return ResponseEntity.ok(adminAnalyticsService.getFunnelMetrics(startDate, endDate, region));
    }

    @GetMapping("/cohort")
    @Operation(summary = "Get cohort retention data")
    public ResponseEntity<List<CohortRetention>> getCohortRetention(
            @RequestParam(required = false) LocalDate cohortMonth,
            @RequestParam(required = false) String region) {
        return ResponseEntity.ok(adminAnalyticsService.getCohortRetention(cohortMonth, region));
    }

    @GetMapping("/ltv")
    @Operation(summary = "Get LTV metrics for all providers")
    public ResponseEntity<List<LtvMetrics>> getLtvMetrics() {
        return ResponseEntity.ok(adminAnalyticsService.getLtvMetrics());
    }

    @GetMapping("/ltv/{providerId}")
    @Operation(summary = "Get LTV metrics for specific provider")
    public ResponseEntity<LtvMetrics> getLtvMetricsByProvider(@PathVariable String providerId) {
        return adminAnalyticsService.getLtvMetricsByProvider(providerId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}