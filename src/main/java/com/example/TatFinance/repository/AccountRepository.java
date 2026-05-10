package com.example.TatFinance.repository;

import com.example.TatFinance.entity.Account;
import com.example.TatFinance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Set<Account> findAllByUserId(Long userId);

    Set<Account> findAllByUserIdAndArchivedFalse(Long userId);

    List<Account> findAllByUserIdAndArchivedTrue(Long userId);

    Optional<Account> findByUserIdAndName(Long userId, String name);

    Optional<Account> findByIdAndUser(Long id, User user);

    void deleteByUserId(Long userId);


}
