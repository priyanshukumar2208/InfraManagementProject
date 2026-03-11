# Infrastructure Management Analytics API

## Project Overview

This is a **Spring Boot REST API** for **infrastructure management analytics** built with enterprise-grade backend architecture. It demonstrates:

- **System Design** principles for analytics systems
- **Database optimization** with proper indexing and query aggregation
- **REST API design** with clean separation of concerns
- **Spring Data JDBC** for efficient database queries
- **Weighted forecasting** algorithms for cost prediction
- **Cohort analysis** for retention metrics
- **Percentile calculations** for distribution analysis

## Architecture Overview

```
┌─────────────────────────────┐
│    REST Controller Layer     │
│  (AnalyticsController.java)  │
└──────────────┬──────────────┘
               │
┌──────────────▼──────────────┐
│    Service Layer            │
│  (AnalyticsService.java)    │
│  - Business Logic           │
│  - Validation               │
└──────────────┬──────────────┘
               │
┌──────────────▼──────────────┐
│    Repository Layer         │
│ (AnalyticsRepository.java)  │
│  - Complex SQL Queries      │
│  - Data Aggregation         │
└──────────────┬──────────────┘
               │
┌──────────────▼──────────────┐
│   MySQL Database            │
│  - Optimized Indexes        │
│  - Denormalized Views       │
└─────────────────────────────┘
```

## Database Schema

### Entities

1. **providers** - Cloud providers (AWS, Azure, GCP)
2. **subscriptions** - Service subscriptions with status tracking
3. **usage_records** - Usage metrics over time
4. **cost_records** - Cost data for billing analysis

### Key Indexes

All tables have optimized indexes on:
- Foreign key relationships
- Date columns (for time-series queries)
- Status columns (for filtering)

## Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 4.0.3
- **Database**: MySQL 8.0+
- **ORM**: Spring Data JDBC (JdbcTemplate)
- **Build**: Maven
- **Key Dependencies**: Lombok, Jackson, Validation

## API Endpoints

### 1. Summary Analytics
```
GET /api/analytics/summary
```

**Response:**
```json
{
  "totalUsageCost": "12500.50",
  "totalUsage": 5000.0,
  "totalSubscriptions": 6,
  "activeSubscriptions": 5,
  "avgSubscriptionValue": "2250.00",
  "activeMRR": "10000.00",
  "churnRate": 0.1667,
  "momCostDelta": "500.25"
}
```

**Metrics Provided:**
- Total Cost: Sum of all billing
- Active MRR: Monthly Recurring Revenue (only ACTIVE subscriptions)
- Total/Active Subscriptions: Count by status
- Churn Rate: (Cancelled / Total)
- MoM Delta: Current month vs previous month cost difference

---

### Swagger/OpenAPI
Access the interactive API documentation at:
```
GET /swagger-ui.html
```
or
```
GET /api-docs
```

You can explore and test every endpoint from the UI.

### 2. Usage Trends
```
GET /api/analytics/usage/trends?granularity=daily|weekly|monthly
```

**Query Parameters:**
- `granularity` (optional): `daily`, `weekly`, or `monthly` (default: `daily`)

**Response:**
```json
[
  {
    "period": "2024-03-01",
    "usage": 1200.5,
    "percentageChange": 15.3
  },
  {
    "period": "2024-02-29",
    "usage": 1041.3,
    "percentageChange": -5.2
  }
]
```

**Calculations:**
- Period-over-period percentage change
- Sorted by date (descending)
- Last 90 days of data

---

### 3. Cost Forecast
```
GET /api/analytics/cost/forecast
```

**Response:**
```json
[
  {
    "monthsAhead": 1,
    "projectedCost": "12250.00",
    "confidence": "HIGH"
  },
  {
    "monthsAhead": 2,
    "projectedCost": "12250.00",
    "confidence": "HIGH"
  },
  {
    "monthsAhead": 3,
    "projectedCost": "12250.00",
    "confidence": "HIGH"
  }
]
```

**Algorithm:**
- Weighted rolling average of last 3 months
- Weights: [0.5, 0.3, 0.2] (recent months weighted higher)
- 3-month forecast

---

### 4. Provider Comparison
```
GET /api/analytics/providers/compare
```

**Response:**
```json
[
  {
    "provider": "AWS",
    "usage": 2500.0,
    "cost": "7500.00",
    "subscriptionCount": 2,
    "avgCost": "3750.00",
    "costPerUsageUnit": 3.0,
    "percentOfTotalSpend": 60.0
  },
  {
    "provider": "AZURE",
    "usage": 1500.0,
    "cost": "5500.00",
    "subscriptionCount": 2,
    "avgCost": "2750.00",
    "costPerUsageUnit": 3.67,
    "percentOfTotalSpend": 40.0
  }
]
```

**Metrics:**
- Cost per usage unit (efficiency)
- % of total spend (market share)
- Subscription count per provider

---

### 5. Top Subscriptions
```
GET /api/analytics/subscriptions/top?sort=cost|usage|efficiency&limit=N
```

**Query Parameters:**
- `sort` (optional): `cost`, `usage`, or `efficiency` (default: `cost`)
- `limit` (optional): Number of results, max 100 (default: 10)

**Response:**
```json
[
  {
    "id": 1,
    "subscriptionName": "AWS-Compute-Production",
    "provider": "AWS",
    "monthlyCost": "5000.00",
    "totalUsage": 2000.0,
    "efficiencyRatio": 0.4
  },
  {
    "id": 3,
    "subscriptionName": "Azure-VMs",
    "provider": "AZURE",
    "monthlyCost": "3500.00",
    "totalUsage": 1000.0,
    "efficiencyRatio": 0.286
  }
]
```

**Sort Options:**
- `cost`: Monthly cost (highest first)
- `usage`: Total usage units (highest first)
- `efficiency`: Usage per dollar (highest first)

---

### 6. Cost Breakdown
```
GET /api/analytics/cost/breakdown
```

**Response:**
```json
[
  {
    "dimension": "provider",
    "category": "AWS",
    "totalCost": "7500.00",
    "percentOfTotal": 60.0,
    "usageUnits": 2500.0
  },
  {
    "dimension": "provider",
    "category": "AZURE",
    "totalCost": "5000.00",
    "percentOfTotal": 40.0,
    "usageUnits": 1500.0
  },
  {
    "dimension": "status",
    "category": "ACTIVE",
    "totalCost": "12000.00",
    "percentOfTotal": 96.0,
    "usageUnits": 4000.0
  },
  {
    "dimension": "status",
    "category": "PAUSED",
    "totalCost": "500.00",
    "percentOfTotal": 4.0,
    "usageUnits": 0.0
  }
]
```

**Dimensions:**
- Provider breakdown
- Status breakdown (ACTIVE, PAUSED, CANCELLED)

---

### 7. Cohort Analysis
```
GET /api/analytics/subscriptions/cohorts
```

**Response:**
```json
[
  {
    "cohortMonth": "2024-03",
    "cohortSize": 1,
    "avgSpendPerSubscription": "1500.00",
    "retentionRate": 1.0,
    "monthsAlive": 0
  },
  {
    "cohortMonth": "2024-02",
    "cohortSize": 2,
    "avgSpendPerSubscription": "2100.00",
    "retentionRate": 1.0,
    "monthsAlive": 1
  },
  {
    "cohortMonth": "2024-01",
    "cohortSize": 2,
    "avgSpendPerSubscription": "2650.00",
    "retentionRate": 0.5,
    "monthsAlive": 2
  }
]
```

**Metrics:**
- Cohort size by start month
- Retention rate: (Active / Total in cohort)
- Average spend per subscription
- Months alive since subscription start

---

### 8. Usage Percentiles
```
GET /api/analytics/usage/percentiles
```

**Response:**
```json
[
  {
    "percentile": "p50",
    "provider": "AWS",
    "usageValue": 1200.0
  },
  {
    "percentile": "p75",
    "provider": "AWS",
    "usageValue": 1800.0
  },
  {
    "percentile": "p90",
    "provider": "AWS",
    "usageValue": 2400.0
  },
  {
    "percentile": "p99",
    "provider": "AWS",
    "usageValue": 2950.0
  }
]
```

**Distribution Analysis:**
- p50, p75, p90, p99 percentiles by provider
- Identifies usage spikes and outliers

---

## Setup Instructions

### 1. Database Setup

```sql
-- Create database
CREATE DATABASE infra_management;
USE infra_management;
```

Then run the SQL schema from `src/main/resources/schema.sql`

### 2. Application Configuration

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/infra_management
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Build and Run

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run
```

The API will be available at: `http://localhost:8080`

### 4. Test Health Check

```bash
curl http://localhost:8080/api/analytics/health
```

## Performance Optimization Strategies

### 1. Indexing
- Indexes on foreign keys for join operations
- Indexes on date columns for time-series queries
- Indexes on status columns for filtering

### 2. Query Optimization
- All aggregations computed in database using SQL
- Joins instead of N+1 queries
- Sorted aggregate queries use LIMIT for pagination

### 3. Connection Pooling
- HikariCP auto-configured by Spring Boot
- Pool size: 10 (configurable)

### 4. Caching (Optional Enhancement)
- Add Redis for caching `/summary` (5-minute TTL)
- Pre-aggregate daily data in separate table

## Interview Talking Points

### Backend Architecture
- **3-layer architecture**: Controller → Service → Repository
- **Spring JDBC**: Why JDBC over JPA for analytical queries (control, performance)
- **DTOs**: Separation between domain models and API contracts

### Database Design
- **Normalization**: Separate tables for providers, subscriptions, usage, costs
- **Foreign keys**: Referential integrity with CASCADE deletes
- **Indexes**: Critical for analytical queries on large datasets

### Query Optimization
- **Joins vs N+1**: Always use single SQL join query
- **Aggregation in DB**: SUM, AVG, COUNT in SQL, not Java
- **Pagination**: LIMIT/OFFSET for large result sets

### Analytics Patterns
- **Weighted forecasting**: Recent data weighted higher for predictions
- **Cohort analysis**: Track retention and engagement over time
- **Percentiles**: Identify distribution outliers (spikes, dips)
- **Cost attribution**: MoM delta, churn rate, efficiency ratios

### Scalability Considerations
- **Denormalization**: Pre-aggregated tables for dashboards
- **Event streaming**: Kafka for real-time usage events
- **Time-series DB**: InfluxDB or TimescaleDB for metrics
- **Sharding**: Partition by provider_id for multi-tenant scale

## Sample Data

The schema includes sample providers (AWS, Azure, GCP) and subscriptions. Add more data:

```sql
INSERT INTO providers (name) VALUES ('NEW_PROVIDER');

INSERT INTO subscriptions 
(provider_id, subscription_name, status, monthly_cost, start_date) 
VALUES (1, 'Test-Sub', 'ACTIVE', 1000.00, CURDATE());

INSERT INTO usage_records (subscription_id, usage_units, usage_date)
VALUES (1, 100.5, CURDATE());

INSERT INTO cost_records (subscription_id, cost_amount, billing_date)
VALUES (1, 1000.00, CURDATE());
```

## Error Handling

All endpoints return appropriate HTTP status codes:
- **200**: Success
- **400**: Bad request (invalid parameters)
- **404**: Not found
- **500**: Server error

## Future Enhancements

1. **Real-time streaming**: Kafka events for usage updates
2. **Machine learning**: Anomaly detection for cost spikes
3. **Alerts**: Threshold-based notifications for churn risk
4. **Export**: CSV/Excel export of analytics reports
5. **Dashboards**: Frontend integration with charts
6. **Multi-tenancy**: Tenant isolation at data level
7. **Caching**: Redis for frequently accessed reports

---

**Built for Interview Success** ✅
- Demonstrates system design thinking
- Shows database optimization knowledge  
- Illustrates clean code architecture
- Includes production-ready best practices
