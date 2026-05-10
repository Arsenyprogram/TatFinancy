package com.example.TatFinance.dto;


import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {

    private Long id;
    private String name;
    private String description;
    private BigDecimal balance;
    private String currencyCode;
}
