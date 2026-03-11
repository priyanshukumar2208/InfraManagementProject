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
public class ProviderComparisonDTO {
    private String provider;
    private Double usage;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal cost;
    
    private Long subscriptionCount;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal avgCost;
    
    private Double costPerUsageUnit;
    
    private Double percentOfTotalSpend;
}
