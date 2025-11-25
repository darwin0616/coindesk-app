package com.jky.coindesk.service;

import com.jky.coindesk.dto.CurrencyDto;
import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.dto.coindesk.BpiDetail;
import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import com.jky.coindesk.entity.Currency;
import com.jky.coindesk.repository.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class CurrencyService {

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private CoindeskService coindeskService;

    public List<CurrencyInfo> getAllCurrenciesWithRates() {
        List<Currency> currencies = currencyRepository.findAllByOrderByCodeAsc();
        Map<String, BpiDetail> rates = getRates();

        return currencies.stream()
                .map(currency -> toCurrencyInfo(currency, rates.get(currency.getCode())))
                .collect(Collectors.toList());
    }

    public Optional<CurrencyInfo> getCurrencyByCodeWithRate(String code) {
        return currencyRepository.findById(code)
                .map(currency -> {
                    Map<String, BpiDetail> rates = getRates();
                    return toCurrencyInfo(currency, rates.get(code));
                });
    }

    public Optional<Currency> getCurrencyByCode(String code) {
        return currencyRepository.findById(code);
    }
    
    public List<Currency> getAllCurrencies() {
        return currencyRepository.findAllByOrderByCodeAsc();
    }

    public Currency createCurrency(CurrencyDto currencyDto) {
        Currency currency = new Currency();
        currency.setCode(currencyDto.getCode());
        currency.setChineseName(currencyDto.getChineseName());
        return currencyRepository.save(currency);
    }

    public Optional<Currency> updateCurrency(String code, CurrencyDto currencyDto) {
        return currencyRepository.findById(code).map(currency -> {
            currency.setChineseName(currencyDto.getChineseName());
            return currencyRepository.save(currency);
        });
    }

    public boolean deleteCurrency(String code) {
        if (currencyRepository.existsById(code)) {
            currencyRepository.deleteById(code);
            return true;
        }
        return false;
    }

    private Map<String, BpiDetail> getRates() {
        Optional<CoindeskResponse> coindeskResponseOpt = coindeskService.fetchCurrentPrice();
        if (coindeskResponseOpt.isPresent()) {
            CoindeskResponse coindeskResponse = coindeskResponseOpt.get();
            return Stream.of(coindeskResponse.getBpi().getUsd(), coindeskResponse.getBpi().getGbp(), coindeskResponse.getBpi().getEur())
                    .collect(Collectors.toMap(BpiDetail::getCode, Function.identity()));
        }
        return Map.of();
    }

    private CurrencyInfo toCurrencyInfo(Currency currency, BpiDetail bpiDetail) {
        BigDecimal rate = (bpiDetail != null) ? bpiDetail.getRateFloat() : null;
        return CurrencyInfo.builder()
                .code(currency.getCode())
                .chineseName(currency.getChineseName())
                .rate(rate)
                .build();
    }
}