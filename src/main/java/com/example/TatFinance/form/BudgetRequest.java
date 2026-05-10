package com.example.TatFinance.form;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BudgetRequest {

    @NotBlank(message = "Название обязательно")
    @Size(min = 2, max = 100, message = "Название должно быть от 2 до 100 символов")
    private String name;

    @NotNull(message = "Лимит обязателен")
    @Positive(message = "Лимит должен быть положительным")
    private BigDecimal limitAmount;

    @NotBlank(message = "Код валюты обязателен")
    @Size(min = 3, max = 3, message = "Код валюты должен состоять из 3 символов")
    private String currencyCode;

    @NotNull(message = "Дата начала обязательна")
    private LocalDate startDate;

    @NotNull(message = "Дата окончания обязательна")
    private LocalDate endDate;

    private Boolean emailNotificationsEnabled;

    @Min(value = 1, message = "Порог должен быть не меньше 1")
    @Max(value = 100, message = "Порог должен быть не больше 100")
    private Integer thresholdPercent;

    private Set<Long> categoryIds;
}
