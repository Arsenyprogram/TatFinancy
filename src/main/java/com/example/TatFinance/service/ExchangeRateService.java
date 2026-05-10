package com.example.TatFinance.service;

import java.math.BigDecimal;

public interface ExchangeRateService {

    BigDecimal getRate(String fromCurrency, String toCurrency);

    BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount);
}
