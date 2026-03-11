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
@Table("cost_records")
public class CostRecord {
    @Id
    private Long id;
    private Long subscriptionId;
    private BigDecimal costAmount;
    private LocalDate billingDate;
    private LocalDateTime createdAt;
}
