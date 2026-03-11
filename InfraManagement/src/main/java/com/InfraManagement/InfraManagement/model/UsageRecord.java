package com.InfraManagement.InfraManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("usage_records")
public class UsageRecord {
    @Id
    private Long id;
    private Long subscriptionId;
    private Double usageUnits;
    private LocalDate usageDate;
    private LocalDateTime createdAt;
}
