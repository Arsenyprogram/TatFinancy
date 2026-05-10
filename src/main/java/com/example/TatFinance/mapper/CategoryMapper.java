package com.example.TatFinance.mapper;

import com.example.TatFinance.dto.CategoryDto;
import com.example.TatFinance.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toDto(Category category);

    Category toEntity(CategoryDto categoryDto);
}
