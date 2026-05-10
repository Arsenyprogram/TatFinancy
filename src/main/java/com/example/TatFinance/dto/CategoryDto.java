package com.example.TatFinance.dto;
import com.example.TatFinance.enums.CategoryType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {

    private Long id;
    private String name;
    private CategoryType type;
    private String icon;
    private Long userId;

}
