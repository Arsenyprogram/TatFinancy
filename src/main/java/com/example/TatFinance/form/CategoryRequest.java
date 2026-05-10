package com.example.TatFinance.form;

import com.example.TatFinance.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "Название обязательно")
    @Size(min = 2, max = 100, message = "Название должно быть от 2 до 100 символов")
    private String name;

    @NotNull(message = "Тип категории обязателен")
    private CategoryType type;

    @Size(max = 20, message = "Цвет не должен превышать 20 символов")
    private String color;

    @Size(max = 255, message = "Иконка не должна превышать 255 символов")
    private String icon;
}
