package com.example.TatFinance.service;

import com.example.TatFinance.entity.ExchangeRate;
import com.example.TatFinance.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public BigDecimal getRate(String fromCurrency, String toCurrency) {

        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }

        LocalDate today = LocalDate.now();

        return exchangeRateRepository
                .findTopByBaseCurrencyAndTargetCurrencyAndRateDateOrderByFetchedAtDesc(
                        fromCurrency, toCurrency, today
                )
                .map(ExchangeRate::getRate)
                .orElseGet(() -> fetchFromApi(fromCurrency, toCurrency));
    }

    private BigDecimal fetchFromApi(String from, String to) {

        String url = "https://open.er-api.com/v6/latest/" + from;



        Map response = restTemplate.getForObject(url, Map.class);

        if (response == null || !"success".equals(response.get("result"))) {
            throw new RuntimeException("Currency API error");
        }

        Map<String, Object> rates = (Map<String, Object>) response.get("rates");

        if (rates == null || !rates.containsKey(to)) {
            throw new RuntimeException("Currency not supported: " + to);
        }

        Double rateValue = (Double) rates.get(to);

        BigDecimal rate = BigDecimal.valueOf(rateValue);

        ExchangeRate exchangeRate = ExchangeRate.builder()
                .baseCurrency(from)
                .targetCurrency(to)
                .rate(rate)
                .rateDate(LocalDate.now())
                .source(url + "?from=" + from + "&to=" + to)
                .fetchedAt(LocalDateTime.now())
                .build();

        exchangeRateRepository.save(exchangeRate);


        return rate;
    }

    @Override
    public BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount) {
        BigDecimal rate = getRate(fromCurrency, toCurrency);
        log.info("Convert from {} to {}", fromCurrency, toCurrency);
        log.info(rate.toString());
        return amount.multiply(rate);
    }
}