package com.example.TatFinance.form;

import com.example.TatFinance.enums.TransactionType;
import jakarta.validation.constraints.*;
import jakarta.validation.groups.Default;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    public interface OnCreate extends Default {
    }

    @NotBlank(message = "Название обязательно", groups = OnCreate.class)
    @Size(min = 2, max = 100, message = "Название должно быть от 2 до 100 символов", groups = OnCreate.class)
    private String title;

    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String description;

    @NotNull(message = "Тип обязателен", groups = OnCreate.class)
    private TransactionType type;

    @NotNull(message = "Сумма обязательна")
    @Positive(message = "Сумма должна быть положительной")
    private BigDecimal amount;

    @NotBlank(message = "Код валюты обязателен", groups = OnCreate.class)
    @Size(min = 3, max = 3, message = "Код валюты должен состоять из 3 символов", groups = OnCreate.class)
    private String currencyCode;

    @NotNull(message = "Счёт обязателен", groups = OnCreate.class)
    private Long accountId;

    private Long categoryId;

    @NotNull(message = "Дата обязательна", groups = OnCreate.class)
    private LocalDate transactionDate;
}
