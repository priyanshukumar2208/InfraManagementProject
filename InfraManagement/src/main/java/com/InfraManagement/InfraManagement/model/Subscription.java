package com.InfraManagement.InfraManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("subscriptions")
public class Subscription {
    @Id
    private Long id;
    private Long providerId;
    private String subscriptionName;
    private String status;
    private BigDecimal monthlyCost;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
}
