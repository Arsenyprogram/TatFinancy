package com.example.TatFinance.mapper;

import com.example.TatFinance.dto.TransactionDto;
import com.example.TatFinance.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(source = "account.name", target = "accountName")
    TransactionDto toDto(Transaction transaction);

    Transaction toEntity(Transaction transaction);
}
