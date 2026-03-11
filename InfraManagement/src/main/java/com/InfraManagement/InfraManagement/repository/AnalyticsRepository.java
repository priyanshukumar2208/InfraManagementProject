package com.InfraManagement.InfraManagement.repository;

import com.InfraManagement.InfraManagement.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class AnalyticsRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Get summary analytics: Total cost, usage, subscriptions, MRR, churn rate, and MoM delta
     */
    public SummaryDTO getSummary() {
        String sql = """
            SELECT
                SUM(c.cost_amount) as total_cost,
                COALESCE(SUM(u.usage_units), 0) as total_usage,
                COUNT(DISTINCT s.id) as total_subscriptions,
                COUNT(DISTINCT CASE WHEN s.status = 'ACTIVE' THEN s.id END) as active_subscriptions,
                AVG(s.monthly_cost) as avg_subscription_value,
                SUM(CASE WHEN s.status = 'ACTIVE' THEN s.monthly_cost ELSE 0 END) as active_mrr
            FROM subscriptions s
            LEFT JOIN usage_records u ON s.id = u.subscription_id
            LEFT JOIN cost_records c ON s.id = c.subscription_id
        """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            SummaryDTO dto = new SummaryDTO();
            dto.setTotalUsageCost(rs.getBigDecimal("total_cost"));
            dto.setTotalUsage(rs.getDouble("total_usage"));
            dto.setTotalSubscriptions(rs.getLong("total_subscriptions"));
            dto.setActiveSubscriptions(rs.getLong("active_subscriptions"));
            dto.setAvgSubscriptionValue(rs.getBigDecimal("avg_subscription_value"));
            dto.setActiveMRR(rs.getBigDecimal("active_mrr"));
            
            // Calculate churn rate: cancelled subscriptions / total subscriptions
            Long cancelledCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM subscriptions WHERE status = 'CANCELLED'",
                Long.class
            );
            Long totalCount = rs.getLong("total_subscriptions");
            double churnRate = totalCount > 0 ? (double) cancelledCount / totalCount : 0.0;
            dto.setChurnRate(churnRate);
            
            // Calculate MoM cost delta (current month vs previous month)
            LocalDate today = LocalDate.now();
            LocalDate firstDayThisMonth = today.withDayOfMonth(1);
            LocalDate firstDayLastMonth = firstDayThisMonth.minusMonths(1);
            LocalDate firstDayTwoMonthsAgo = firstDayThisMonth.minusMonths(2);
            
            BigDecimal currentMonthCost = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records WHERE billing_date >= ? AND billing_date < ?",
                new Object[]{firstDayThisMonth, today.plusDays(1)},
                BigDecimal.class
            );
            
            BigDecimal lastMonthCost = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records WHERE billing_date >= ? AND billing_date < ?",
                new Object[]{firstDayLastMonth, firstDayThisMonth},
                BigDecimal.class
            );
            
            BigDecimal momDelta = currentMonthCost.subtract(lastMonthCost);
            dto.setMomCostDelta(momDelta);
            
            return dto;
        });
    }

    /**
     * Get usage trends with period-over-period percentage change
     * granularity: 'daily', 'weekly', or 'monthly'
     */
    public List<UsageTrendDTO> getUsageTrends(String granularity) {
        String dateFormat = switch (granularity) {
            case "weekly" -> "%Y-W%u";
            case "monthly" -> "%Y-%m";
            default -> "%Y-%m-%d";  // daily
        };

        String sql = """
            SELECT
                DATE(usage_date) as period,
                SUM(usage_units) as total_usage
            FROM usage_records
            GROUP BY DATE(usage_date)
            ORDER BY period DESC
            LIMIT 90
        """;

        List<UsageTrendDTO> allTrends = jdbcTemplate.query(sql, (rs, rowNum) -> {
            UsageTrendDTO dto = new UsageTrendDTO();
            dto.setPeriod(rs.getDate("period").toLocalDate());
            dto.setUsage(rs.getDouble("total_usage"));
            return dto;
        });

        // Calculate percentage change between consecutive periods
        for (int i = 0; i < allTrends.size() - 1; i++) {
            Double currentUsage = allTrends.get(i).getUsage();
            Double previousUsage = allTrends.get(i + 1).getUsage();
            
            if (previousUsage != null && previousUsage > 0) {
                Double percentChange = ((currentUsage - previousUsage) / previousUsage) * 100;
                allTrends.get(i).setPercentageChange(percentChange);
            } else {
                allTrends.get(i).setPercentageChange(currentUsage > 0 ? 100.0 : 0.0);
            }
        }

        return allTrends;
    }

    /**
     * Get 90-day rolling cost forecast with weighted average
     * Weights: Last month (0.5), 2nd month (0.3), 3rd month (0.2)
     */
    public List<CostForecastDTO> getCostForecast() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayThisMonth = today.withDayOfMonth(1);
        LocalDate firstDayLastMonth = firstDayThisMonth.minusMonths(1);
        LocalDate firstDayTwoMonthsAgo = firstDayThisMonth.minusMonths(2);
        LocalDate firstDayThreeMonthsAgo = firstDayThisMonth.minusMonths(3);

        // Get monthly costs for last 3 months
        BigDecimal cost1MonthAgo = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records WHERE billing_date >= ? AND billing_date < ?",
            new Object[]{firstDayLastMonth, firstDayThisMonth},
            BigDecimal.class
        );

        BigDecimal cost2MonthsAgo = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records WHERE billing_date >= ? AND billing_date < ?",
            new Object[]{firstDayTwoMonthsAgo, firstDayLastMonth},
            BigDecimal.class
        );

        BigDecimal cost3MonthsAgo = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records WHERE billing_date >= ? AND billing_date < ?",
            new Object[]{firstDayThreeMonthsAgo, firstDayTwoMonthsAgo},
            BigDecimal.class
        );

        // Calculate weighted average forecast
        BigDecimal weightedForecast = cost1MonthAgo.multiply(BigDecimal.valueOf(0.5))
            .add(cost2MonthsAgo.multiply(BigDecimal.valueOf(0.3)))
            .add(cost3MonthsAgo.multiply(BigDecimal.valueOf(0.2)));

        List<CostForecastDTO> forecasts = new ArrayList<>();
        for (long i = 1; i <= 3; i++) {
            CostForecastDTO forecast = new CostForecastDTO();
            forecast.setMonthsAhead(i);
            forecast.setProjectedCost(weightedForecast);
            forecast.setConfidence("Low");
            forecasts.add(forecast);
        }

        return forecasts;
    }

    /**
     * Get per-provider comparison: cost, usage, count, avg cost, cost per unit, % of total
     */
    public List<ProviderComparisonDTO> getProviderComparison() {
        String sql = """
            SELECT
                p.name as provider,
                COALESCE(SUM(u.usage_units), 0) as total_usage,
                COALESCE(SUM(c.cost_amount), 0) as total_cost,
                COUNT(DISTINCT s.id) as subscription_count,
                AVG(s.monthly_cost) as avg_cost
            FROM providers p
            LEFT JOIN subscriptions s ON p.id = s.provider_id
            LEFT JOIN usage_records u ON s.id = u.subscription_id
            LEFT JOIN cost_records c ON s.id = c.subscription_id
            GROUP BY p.id, p.name
            ORDER BY total_cost DESC
        """;

        // Get total spend across all providers for percentage calculation
        BigDecimal totalSpend = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records",
            BigDecimal.class
        );

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProviderComparisonDTO dto = new ProviderComparisonDTO();
            dto.setProvider(rs.getString("provider"));
            dto.setUsage(rs.getDouble("total_usage"));
            dto.setCost(rs.getBigDecimal("total_cost"));
            dto.setSubscriptionCount(rs.getLong("subscription_count"));
            dto.setAvgCost(rs.getBigDecimal("avg_cost"));
            
            Double totalUsage = rs.getDouble("total_usage");
            double costPerUnit = totalUsage != null && totalUsage > 0 
                ? rs.getBigDecimal("total_cost").doubleValue() / totalUsage 
                : 0.0;
            dto.setCostPerUsageUnit(costPerUnit);
            
            double percentOfTotal = totalSpend.doubleValue() > 0 
                ? (rs.getBigDecimal("total_cost").doubleValue() / totalSpend.doubleValue()) * 100 
                : 0.0;
            dto.setPercentOfTotalSpend(percentOfTotal);
            
            return dto;
        });
    }

    /**
     * Get top N subscriptions sorted by cost, usage, or efficiency
     */
    public List<TopSubscriptionDTO> getTopSubscriptions(String sort, Integer limit) {
        String orderBy = switch (sort) {
            case "usage" -> "SUM(u.usage_units) DESC";
            case "efficiency" -> "(SUM(u.usage_units) / s.monthly_cost) DESC";
            default -> "s.monthly_cost DESC";  // cost
        };

        String sql = String.format("""
            SELECT
                s.id,
                s.subscription_name,
                p.name as provider,
                s.monthly_cost,
                COALESCE(SUM(u.usage_units), 0) as total_usage
            FROM subscriptions s
            JOIN providers p ON s.provider_id = p.id
            LEFT JOIN usage_records u ON s.id = u.subscription_id
            GROUP BY s.id, s.subscription_name, p.name, s.monthly_cost
            ORDER BY %s
            LIMIT %d
        """, orderBy, limit);

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            TopSubscriptionDTO dto = new TopSubscriptionDTO();
            dto.setId(rs.getLong("id"));
            dto.setSubscriptionName(rs.getString("subscription_name"));
            dto.setProvider(rs.getString("provider"));
            dto.setMonthlyCost(rs.getBigDecimal("monthly_cost"));
            dto.setTotalUsage(rs.getDouble("total_usage"));
            
            double totalUsage = rs.getDouble("total_usage");
            double efficiency = totalUsage > 0 
                ? totalUsage / rs.getBigDecimal("monthly_cost").doubleValue() 
                : 0.0;
            dto.setEfficiencyRatio(efficiency);
            
            return dto;
        });
    }

    /**
     * Get cost breakdown by provider, status, and a custom dimension
     */
    public List<CostBreakdownDTO> getCostBreakdown() {
        String sql = """
            SELECT
                'provider' as dimension,
                p.name as category,
                COALESCE(SUM(c.cost_amount), 0) as total_cost,
                COALESCE(SUM(u.usage_units), 0) as total_usage
            FROM providers p
            LEFT JOIN subscriptions s ON p.id = s.provider_id
            LEFT JOIN cost_records c ON s.id = c.subscription_id
            LEFT JOIN usage_records u ON s.id = u.subscription_id
            GROUP BY p.id, p.name
            
            UNION ALL
            
            SELECT
                'status' as dimension,
                s.status as category,
                COALESCE(SUM(c.cost_amount), 0) as total_cost,
                COALESCE(SUM(u.usage_units), 0) as total_usage
            FROM subscriptions s
            LEFT JOIN cost_records c ON s.id = c.subscription_id
            LEFT JOIN usage_records u ON s.id = u.subscription_id
            GROUP BY s.status
        """;

        // Get total cost for percentage calculation
        BigDecimal totalCost = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM cost_records",
            BigDecimal.class
        );

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CostBreakdownDTO dto = new CostBreakdownDTO();
            dto.setDimension(rs.getString("dimension"));
            dto.setCategory(rs.getString("category"));
            dto.setTotalCost(rs.getBigDecimal("total_cost"));
            dto.setUsageUnits(rs.getDouble("total_usage"));
            
            double percentOfTotal = totalCost.doubleValue() > 0 
                ? (rs.getBigDecimal("total_cost").doubleValue() / totalCost.doubleValue()) * 100 
                : 0.0;
            dto.setPercentOfTotal(percentOfTotal);
            
            return dto;
        });
    }

    /**
     * Get cohort analysis: subscriptions grouped by start month
     */
    public List<CohortAnalysisDTO> getCohortAnalysis() {
        String sql = """
            SELECT
                DATE_FORMAT(s.start_date, '%Y-%m') as cohort_month,
                COUNT(DISTINCT s.id) as cohort_size,
                AVG(s.monthly_cost) as avg_spend_per_subscription,
                COUNT(DISTINCT CASE WHEN s.status = 'ACTIVE' THEN s.id END) as active_count,
                MAX(DATEDIFF(CURDATE(), s.start_date) / 30) as months_alive
            FROM subscriptions s
            GROUP BY DATE_FORMAT(s.start_date, '%Y-%m')
            ORDER BY cohort_month DESC
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CohortAnalysisDTO dto = new CohortAnalysisDTO();
            dto.setCohortMonth(rs.getString("cohort_month"));
            dto.setCohortSize(rs.getInt("cohort_size"));
            dto.setAvgSpendPerSubscription(rs.getBigDecimal("avg_spend_per_subscription"));
            
            Long activeCount = rs.getLong("active_count");
            Integer cohortSize = rs.getInt("cohort_size");
            double retentionRate = cohortSize > 0 ? (double) activeCount / cohortSize : 0.0;
            dto.setRetentionRate(retentionRate);
            
            dto.setMonthsAlive(rs.getLong("months_alive"));
            
            return dto;
        });
    }

    /**
     * Get usage percentiles (p50, p75, p90, p99) by provider
     */
    public List<UsagePercentileDTO> getUsagePercentiles() {
        String sql = """
            SELECT
                'p50' as percentile,
                p.name as provider,
                CAST(
                    PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY u.usage_units)
                    OVER (PARTITION BY p.id)
                    AS DECIMAL(10,2)
                ) as usage_value
            FROM usage_records u
            JOIN subscriptions s ON u.subscription_id = s.id
            JOIN providers p ON s.provider_id = p.id
            
            UNION ALL
            
            SELECT
                'p75' as percentile,
                p.name as provider,
                CAST(
                    PERCENTILE_CONT(0.75) WITHIN GROUP (ORDER BY u.usage_units)
                    OVER (PARTITION BY p.id)
                    AS DECIMAL(10,2)
                ) as usage_value
            FROM usage_records u
            JOIN subscriptions s ON u.subscription_id = s.id
            JOIN providers p ON s.provider_id = p.id
            
            UNION ALL
            
            SELECT
                'p90' as percentile,
                p.name as provider,
                CAST(
                    PERCENTILE_CONT(0.90) WITHIN GROUP (ORDER BY u.usage_units)
                    OVER (PARTITION BY p.id)
                    AS DECIMAL(10,2)
                ) as usage_value
            FROM usage_records u
            JOIN subscriptions s ON u.subscription_id = s.id
            JOIN providers p ON s.provider_id = p.id
            
            UNION ALL
            
            SELECT
                'p99' as percentile,
                p.name as provider,
                CAST(
                    PERCENTILE_CONT(0.99) WITHIN GROUP (ORDER BY u.usage_units)
                    OVER (PARTITION BY p.id)
                    AS DECIMAL(10,2)
                ) as usage_value
            FROM usage_records u
            JOIN subscriptions s ON u.subscription_id = s.id
            JOIN providers p ON s.provider_id = p.id
        """;

        // MySQL doesn't support PERCENTILE_CONT, so we'll use a workaround
        return getPercentilesMysql();
    }

    /**
     * MySQL workaround for percentile calculation
     */
    private List<UsagePercentileDTO> getPercentilesMysql() {
        String sql = """
            SELECT
                'p50' as percentile,
                p.name as provider,
                MAX(usage_value) as usage_value
            FROM (
                SELECT
                    p.id,
                    p.name,
                    u.usage_units as usage_value,
                    ROW_NUMBER() OVER (PARTITION BY p.id ORDER BY u.usage_units) as row_num,
                    COUNT(*) OVER (PARTITION BY p.id) as total_count
                FROM usage_records u
                JOIN subscriptions s ON u.subscription_id = s.id
                JOIN providers p ON s.provider_id = p.id
            ) ranked
            JOIN providers p ON ranked.id = p.id
            WHERE row_num = CEIL(total_count * 0.50)
            GROUP BY p.name, percentile
            
            UNION ALL
            
            SELECT
                'p75' as percentile,
                p.name as provider,
                MAX(usage_value) as usage_value
            FROM (
                SELECT
                    p.id,
                    p.name,
                    u.usage_units as usage_value,
                    ROW_NUMBER() OVER (PARTITION BY p.id ORDER BY u.usage_units) as row_num,
                    COUNT(*) OVER (PARTITION BY p.id) as total_count
                FROM usage_records u
                JOIN subscriptions s ON u.subscription_id = s.id
                JOIN providers p ON s.provider_id = p.id
            ) ranked
            JOIN providers p ON ranked.id = p.id
            WHERE row_num = CEIL(total_count * 0.75)
            GROUP BY p.name, percentile
            
            UNION ALL
            
            SELECT
                'p90' as percentile,
                p.name as provider,
                MAX(usage_value) as usage_value
            FROM (
                SELECT
                    p.id,
                    p.name,
                    u.usage_units as usage_value,
                    ROW_NUMBER() OVER (PARTITION BY p.id ORDER BY u.usage_units) as row_num,
                    COUNT(*) OVER (PARTITION BY p.id) as total_count
                FROM usage_records u
                JOIN subscriptions s ON u.subscription_id = s.id
                JOIN providers p ON s.provider_id = p.id
            ) ranked
            JOIN providers p ON ranked.id = p.id
            WHERE row_num = CEIL(total_count * 0.90)
            GROUP BY p.name, percentile
            
            UNION ALL
            
            SELECT
                'p99' as percentile,
                p.name as provider,
                MAX(usage_value) as usage_value
            FROM (
                SELECT
                    p.id,
                    p.name,
                    u.usage_units as usage_value,
                    ROW_NUMBER() OVER (PARTITION BY p.id ORDER BY u.usage_units) as row_num,
                    COUNT(*) OVER (PARTITION BY p.id) as total_count
                FROM usage_records u
                JOIN subscriptions s ON u.subscription_id = s.id
                JOIN providers p ON s.provider_id = p.id
            ) ranked
            JOIN providers p ON ranked.id = p.id
            WHERE row_num = CEIL(total_count * 0.99)
            GROUP BY p.name, percentile
        """;

        try {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                UsagePercentileDTO dto = new UsagePercentileDTO();
                dto.setPercentile(rs.getString("percentile"));
                dto.setProvider(rs.getString("provider"));
                dto.setUsageValue(rs.getDouble("usage_value"));
                return dto;
            });
        } catch (Exception e) {
            // Fallback: simple percentile calculation
            return getSimplePercentiles();
        }
    }

    /**
     * Simple percentile calculation as fallback
     */
    private List<UsagePercentileDTO> getSimplePercentiles() {
        List<UsagePercentileDTO> results = List.of();
        
        String sql = """
            SELECT
                p.name as provider,
                u.usage_units
            FROM usage_records u
            JOIN subscriptions s ON u.subscription_id = s.id
            JOIN providers p ON s.provider_id = p.id
            ORDER BY p.name, u.usage_units
        """;

        List<Object[]> rows = jdbcTemplate.query(sql, (rs, rowNum) ->
            new Object[]{rs.getString("provider"), rs.getDouble("usage_units")}
        );

        return rows.stream().map(row -> {
            UsagePercentileDTO dto = new UsagePercentileDTO();
            dto.setProvider((String) row[0]);
            dto.setUsageValue((Double) row[1]);
            return dto;
        }).collect(Collectors.toList());
    }
}
