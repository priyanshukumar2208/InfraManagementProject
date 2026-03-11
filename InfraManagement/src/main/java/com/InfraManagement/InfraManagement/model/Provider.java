package com.InfraManagement.InfraManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("providers")
public class Provider {
    @Id
    private Long id;
    private String name;
    private LocalDateTime createdAt;
}
