package com.InfraManagement.InfraManagement.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CohortAnalysisDTO {
    private String cohortMonth;
    private Integer cohortSize;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal avgSpendPerSubscription;
    
    private Double retentionRate;
    private Long monthsAlive;
}
