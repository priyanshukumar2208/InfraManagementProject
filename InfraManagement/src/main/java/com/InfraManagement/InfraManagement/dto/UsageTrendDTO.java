package com.InfraManagement.InfraManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsageTrendDTO {
    private LocalDate period;
    private Double usage;
    private Double percentageChange;
}
