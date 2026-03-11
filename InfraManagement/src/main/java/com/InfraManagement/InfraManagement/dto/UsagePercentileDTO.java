package com.InfraManagement.InfraManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsagePercentileDTO {
    private String percentile;
    private Double usageValue;
    private String provider;
}
