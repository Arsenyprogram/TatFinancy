package com.example.TatFinance.service;

import com.example.TatFinance.dto.AccountDto;
import com.example.TatFinance.entity.Account;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.AccountRequest;
import com.example.TatFinance.form.AccountUpdateRequest;

import java.util.Set;

public interface AccountService {

    void create(User user, AccountRequest accountRequest);

    void update(AccountUpdateRequest accountUpdateRequest, Long id, User user);

    void archive(Long id, User user);

    AccountDto getById(Long id, User user);

    void delete(Long id, User user);

    Set<AccountDto> findAll(Long userId);

    void updateAccountBalance(Account account, Transaction transaction);

    Set<AccountDto> findAllByUserIdAndArchivedTrue(Long userId);

    Set<AccountDto> findAllByUserIdAndArchivedFalse(Long userId);

    Account getEntityById(Long id, User user);


}
