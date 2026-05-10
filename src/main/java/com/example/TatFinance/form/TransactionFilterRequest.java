package com.example.TatFinance.form;
import com.example.TatFinance.enums.TransactionType;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionFilterRequest {

    private Long accountId;
    private Long categoryId;
    private TransactionType type;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
