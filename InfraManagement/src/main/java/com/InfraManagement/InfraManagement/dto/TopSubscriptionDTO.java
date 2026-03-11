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
public class TopSubscriptionDTO {
    private Long id;
    private String subscriptionName;
    private String provider;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal monthlyCost;
    
    private Double totalUsage;
    
    private Double efficiencyRatio;
}
