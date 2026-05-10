package com.example.TatFinance.repository;


import com.example.TatFinance.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findTopByBaseCurrencyAndTargetCurrencyAndRateDateOrderByFetchedAtDesc(
            String baseCurrency,
            String targetCurrency,
            LocalDate rateDate
    );
}
