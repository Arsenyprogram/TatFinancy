package com.example.TatFinance.dto;

import com.example.TatFinance.enums.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDto {

    private Long id;
    private String title;
    private TransactionType type;

    private BigDecimal amountOriginal;
    private String currencyCodeOriginal;

    private BigDecimal amountInBaseCurrency;

    private LocalDate transactionDate;

    private Long categoryId;
    private String categoryName;
    private String accountName;
}