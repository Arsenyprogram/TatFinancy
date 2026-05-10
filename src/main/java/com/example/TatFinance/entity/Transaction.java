package com.example.TatFinance.entity;



import com.example.TatFinance.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private BigDecimal amountOriginal;

    private String currencyCodeOriginal;

    private BigDecimal exchangeRateToBase;

    private BigDecimal amountInBaseCurrency;

    private LocalDate transactionDate;

    private LocalDateTime createdAt;

    private String receiptFileName;
    private String receiptPath;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}