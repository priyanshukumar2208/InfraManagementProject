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
public class SummaryDTO {
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalUsageCost;
    
    private Double totalUsage;
    
    private Long totalSubscriptions;
    
    private Long activeSubscriptions;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal avgSubscriptionValue;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal activeMRR;
    
    private Double churnRate;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal momCostDelta;
}
