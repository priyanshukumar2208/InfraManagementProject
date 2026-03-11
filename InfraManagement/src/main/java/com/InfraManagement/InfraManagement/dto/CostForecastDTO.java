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
public class CostForecastDTO {
    private Long monthsAhead;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal projectedCost;
    
    private String confidence;
}
