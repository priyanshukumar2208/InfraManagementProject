package com.InfraManagement.InfraManagement.service;

import com.InfraManagement.InfraManagement.dto.*;
import com.InfraManagement.InfraManagement.repository.AnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    /**
     * Get summary analytics
     */
    public SummaryDTO getSummary() {
        return analyticsRepository.getSummary();
    }

    /**
     * Get usage trends with optional granularity
     */
    public List<UsageTrendDTO> getUsageTrends(String granularity) {
        if (granularity == null || granularity.isEmpty()) {
            granularity = "daily";
        }
        
        // Validate granularity
        if (!granularity.matches("(daily|weekly|monthly)")) {
            granularity = "daily";
        }
        
        return analyticsRepository.getUsageTrends(granularity);
    }

    /**
     * Get cost forecast for next 3 months
     */
    public List<CostForecastDTO> getCostForecast() {
        return analyticsRepository.getCostForecast();
    }

    /**
     * Get provider comparison analytics
     */
    public List<ProviderComparisonDTO> getProviderComparison() {
        return analyticsRepository.getProviderComparison();
    }

    /**
     * Get top subscriptions by specified metric
     */
    public List<TopSubscriptionDTO> getTopSubscriptions(String sort, Integer limit) {
        if (sort == null || sort.isEmpty()) {
            sort = "cost";
        }
        
        // Validate sort parameter
        if (!sort.matches("(cost|usage|efficiency)")) {
            sort = "cost";
        }
        
        if (limit == null || limit <= 0 || limit > 100) {
            limit = 10;
        }
        
        return analyticsRepository.getTopSubscriptions(sort, limit);
    }

    /**
     * Get cost breakdown by dimension
     */
    public List<CostBreakdownDTO> getCostBreakdown() {
        return analyticsRepository.getCostBreakdown();
    }

    /**
     * Get cohort analysis by subscription start month
     */
    public List<CohortAnalysisDTO> getCohortAnalysis() {
        return analyticsRepository.getCohortAnalysis();
    }

    /**
     * Get usage percentiles by provider
     */
    public List<UsagePercentileDTO> getUsagePercentiles() {
        return analyticsRepository.getUsagePercentiles();
    }
}
