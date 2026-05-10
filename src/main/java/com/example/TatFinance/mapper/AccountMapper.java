package com.example.TatFinance.mapper;

import com.example.TatFinance.dto.AccountDto;
import com.example.TatFinance.entity.Account;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountDto toDto(Account account);

    Account toEntity(AccountDto accountDto);
}
