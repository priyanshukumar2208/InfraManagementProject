package com.InfraManagement.InfraManagement.controller;

import com.InfraManagement.InfraManagement.dto.*;
import com.InfraManagement.InfraManagement.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * GET /api/analytics/summary
     * Returns: Total cost, active MRR, total subscriptions, total usage, avg subscription value, churn rate, MoM cost delta
     */
    @GetMapping("/summary")
    public ResponseEntity<SummaryDTO> getSummary() {
        SummaryDTO summary = analyticsService.getSummary();
        return ResponseEntity.ok(summary);
    }

    /**
     * GET /api/analytics/usage/trends
     * Query Params: ?granularity=daily|weekly|monthly
     * Returns: Usage over time with period-over-period percentage change
     */
    @GetMapping("/usage/trends")
    public ResponseEntity<List<UsageTrendDTO>> getUsageTrends(
            @RequestParam(value = "granularity", required = false, defaultValue = "daily") String granularity) {
        List<UsageTrendDTO> trends = analyticsService.getUsageTrends(granularity);
        return ResponseEntity.ok(trends);
    }

    /**
     * GET /api/analytics/cost/forecast
     * Returns: Rolling 90-day weighted projection with recent months weighted higher
     */
    @GetMapping("/cost/forecast")
    public ResponseEntity<List<CostForecastDTO>> getCostForecast() {
        List<CostForecastDTO> forecast = analyticsService.getCostForecast();
        return ResponseEntity.ok(forecast);
    }

    /**
     * GET /api/analytics/providers/compare
     * Returns: Per-provider analytics - cost, usage, count, avg cost, cost-per-usage-unit, % of total spend
     */
    @GetMapping("/providers/compare")
    public ResponseEntity<List<ProviderComparisonDTO>> getProviderComparison() {
        List<ProviderComparisonDTO> comparison = analyticsService.getProviderComparison();
        return ResponseEntity.ok(comparison);
    }

    /**
     * GET /api/analytics/subscriptions/top
     * Query Params: ?sort=cost|usage|efficiency&limit=N
     * Returns: Top N subscriptions by specified metric
     */
    @GetMapping("/subscriptions/top")
    public ResponseEntity<List<TopSubscriptionDTO>> getTopSubscriptions(
            @RequestParam(value = "sort", required = false, defaultValue = "cost") String sort,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        List<TopSubscriptionDTO> topSubscriptions = analyticsService.getTopSubscriptions(sort, limit);
        return ResponseEntity.ok(topSubscriptions);
    }

    /**
     * GET /api/analytics/cost/breakdown
     * Returns: Cost split across provider, status, and dimensions
     */
    @GetMapping("/cost/breakdown")
    public ResponseEntity<List<CostBreakdownDTO>> getCostBreakdown() {
        List<CostBreakdownDTO> breakdown = analyticsService.getCostBreakdown();
        return ResponseEntity.ok(breakdown);
    }

    /**
     * GET /api/analytics/subscriptions/cohorts
     * Returns: Subscriptions grouped by start month with retention and avg spend per cohort
     */
    @GetMapping("/subscriptions/cohorts")
    public ResponseEntity<List<CohortAnalysisDTO>> getCohortAnalysis() {
        List<CohortAnalysisDTO> cohorts = analyticsService.getCohortAnalysis();
        return ResponseEntity.ok(cohorts);
    }

    /**
     * GET /api/analytics/usage/percentiles
     * Returns: p50, p75, p90, p99 usage percentiles across subscriptions by provider
     */
    @GetMapping("/usage/percentiles")
    public ResponseEntity<List<UsagePercentileDTO>> getUsagePercentiles() {
        List<UsagePercentileDTO> percentiles = analyticsService.getUsagePercentiles();
        return ResponseEntity.ok(percentiles);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Analytics API is healthy");
        return ResponseEntity.ok(response);
    }
}
