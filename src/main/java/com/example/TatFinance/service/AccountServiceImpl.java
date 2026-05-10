package com.example.TatFinance.service;

import com.example.TatFinance.dto.AccountDto;
import com.example.TatFinance.entity.Account;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.TransactionType;
import com.example.TatFinance.exception.AccountAlreadyExist;
import com.example.TatFinance.exception.NotEnoughMoneyException;
import com.example.TatFinance.exception.ResourceNotFoundException;
import com.example.TatFinance.form.AccountRequest;
import com.example.TatFinance.form.AccountUpdateRequest;
import com.example.TatFinance.mapper.AccountMapper;
import com.example.TatFinance.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final ExchangeRateService exchangeRateService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public void create(User user, AccountRequest accountRequest) {
        if(accountRepository.findByUserIdAndName(user.getId(), accountRequest.getName()).isPresent()){
            throw new AccountAlreadyExist("Account already exist");
        }
        Account account = Account.builder()
                .name(accountRequest.getName())
                .balance(BigDecimal.ZERO)
                .description(accountRequest.getDescription())
                .currencyCode(accountRequest.getCurrencyCode())
                .archived(false)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();
        Account savedAccount = accountRepository.save(account);
        auditLogService.log(
                "INFO",
                "Account",
                "CREATE",
                "Account created: id=" + savedAccount.getId(),
                user.getEmail(),
                null
        );
    }


    @Override
    @Transactional
    public void update(AccountUpdateRequest accountUpdateRequest, Long id, User user){
        Account account = findByIdAndUser(id, user);
        String money = account.getCurrencyCode();
        account.setName(accountUpdateRequest.getName());
        account.setDescription(accountUpdateRequest.getDescription());
        account.setCurrencyCode(accountUpdateRequest.getCurrencyCode());
        account.setBalance(exchangeRateService.convert(money, account.getCurrencyCode(), account.getBalance()));
        auditLogService.log(
                "INFO",
                "Account",
                "UPDATE",
                "Account updated: id=" + account.getId(),
                user.getEmail(),
                null
        );

    }

    @Override
    @Transactional
    public void archive(Long id, User user){
        Account account = findByIdAndUser(id, user);
        account.setArchived(true);
        accountRepository.save(account);
        auditLogService.log(
                "INFO",
                "Account",
                "UPDATE",
                "Account archived: id=" + account.getId(),
                user.getEmail(),
                null
        );
    }

    @Override
    public AccountDto getById(Long id, User user){
        return accountMapper.toDto(findByIdAndUser(id, user));
    }

    @Override
    @Transactional
    public void delete(Long id, User user){
        Account account = findByIdAndUser(id, user);
        accountRepository.delete(account);
        auditLogService.log(
                "INFO",
                "Account",
                "DELETE",
                "Account deleted: id=" + account.getId(),
                user.getEmail(),
                null
        );
    }

    @Override
    public Set<AccountDto> findAll(Long userId){
        return accountRepository.findAllByUserId(userId).stream()
                .map(accountMapper::toDto
                ).collect(Collectors.toSet());
    }

    @Override
    public Set<AccountDto> findAllByUserIdAndArchivedTrue(Long userId) {
        return accountRepository.findAllByUserIdAndArchivedTrue(userId)
                .stream()
                .map(accountMapper::toDto)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<AccountDto> findAllByUserIdAndArchivedFalse(Long userId) {
        return accountRepository.findAllByUserIdAndArchivedFalse(userId)
                .stream()
                .map(accountMapper::toDto)
                .collect(Collectors.toSet());
    }

    @Override
    public void updateAccountBalance(Account account, Transaction transaction) {

        BigDecimal balance = account.getBalance();

        BigDecimal balanceOutcome = exchangeRateService.convert(transaction.getCurrencyCodeOriginal(), account.getCurrencyCode(), transaction.getAmountOriginal());

        if (transaction.getType() == TransactionType.INCOME) {
            balance = balance.add(balanceOutcome);
        } else if (transaction.getType() == TransactionType.EXPENSE) {
            if(balance.compareTo(balanceOutcome) < 0){
                throw new NotEnoughMoneyException("Недостаточно средств");
            }
            balance = balance.subtract(balanceOutcome);
        }


        account.setBalance(balance);
    }


    @Override
    public Account getEntityById(Long id, User user) {
        return findByIdAndUser(id, user);
    }

    private Account findByIdAndUser(Long id, User user){
        return accountRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }
}
