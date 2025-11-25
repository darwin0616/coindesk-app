package com.jky.coindesk.service;

import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.dto.FormattedCoindeskResponse;
import com.jky.coindesk.dto.coindesk.Bpi;
import com.jky.coindesk.dto.coindesk.BpiDetail;
import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import com.jky.coindesk.entity.Currency;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PriceService {

    @Autowired
    private CoindeskService coindeskService;

    @Autowired
    private CurrencyService currencyService;

    public Optional<FormattedCoindeskResponse> getFormattedPriceInfo() {
        Optional<CoindeskResponse> coindeskResponseOpt = coindeskService.fetchCurrentPrice();
        if (coindeskResponseOpt.isEmpty()) {
            return Optional.empty();
        }
        CoindeskResponse coindeskResponse = coindeskResponseOpt.get();

        Map<String, Currency> currencyMap = currencyService.getAllCurrencies().stream()
                .collect(Collectors.toMap(Currency::getCode, Function.identity()));

        Bpi bpi = coindeskResponse.getBpi();
        Map<String, CurrencyInfo> currencyInfoMap = Stream.of(bpi.getUsd(), bpi.getGbp(), bpi.getEur())
                .map(bpiDetail -> {
                    Currency currency = currencyMap.get(bpiDetail.getCode());
                    String chineseName = (currency != null) ? currency.getChineseName() : "N/A";
                    return CurrencyInfo.builder()
                            .code(bpiDetail.getCode())
                            .chineseName(chineseName)
                            .rate(bpiDetail.getRateFloat())
                            .build();
                })
                .collect(Collectors.toMap(CurrencyInfo::getCode, Function.identity()));
        
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        OffsetDateTime odt = OffsetDateTime.parse(coindeskResponse.getTime().getUpdatedISO());
        String formattedTime = odt.format(outputFormatter);

        FormattedCoindeskResponse response = FormattedCoindeskResponse.builder()
                .updateTime(formattedTime)
                .currencies(currencyInfoMap)
                .build();

        return Optional.of(response);
    }
}
