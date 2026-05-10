package com.example.TatFinance.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetDto {

    private Long id;
    private String name;
    private BigDecimal limitAmount;
    private String currencyCode;
    private LocalDate startDate;
    private LocalDate endDate;

    private BigDecimal spent;
    private Integer percentUsed;
}
