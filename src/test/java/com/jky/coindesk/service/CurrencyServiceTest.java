package com.jky.coindesk.service;

import com.jky.coindesk.dto.CurrencyDto;
import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.dto.coindesk.Bpi;
import com.jky.coindesk.dto.coindesk.BpiDetail;
import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import com.jky.coindesk.entity.Currency;
import com.jky.coindesk.repository.CurrencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {

    @Mock
    private CurrencyRepository currencyRepository;
    
    @Mock
    private CoindeskService coindeskService;

    @InjectMocks
    private CurrencyService currencyService;
    
    private CoindeskResponse mockCoindeskResponse() {
        CoindeskResponse mockResponse = new CoindeskResponse();
        Bpi bpi = new Bpi();
        BpiDetail usd = new BpiDetail();
        usd.setCode("USD");
        usd.setRateFloat(BigDecimal.valueOf(50000.0));
        BpiDetail gbp = new BpiDetail();
        gbp.setCode("GBP");
        gbp.setRateFloat(BigDecimal.valueOf(40000.0));
        bpi.setUsd(usd);
        bpi.setGbp(gbp);
        mockResponse.setBpi(bpi);
        return mockResponse;
    }

    @Test
    void testGetAllCurrenciesWithRates() {
        Currency usdCurrency = new Currency();
        usdCurrency.setCode("USD");
        usdCurrency.setChineseName("美元");
        when(currencyRepository.findAllByOrderByCodeAsc()).thenReturn(List.of(usdCurrency));
        when(coindeskService.fetchCurrentPrice()).thenReturn(Optional.of(mockCoindeskResponse()));

        List<CurrencyInfo> currencies = currencyService.getAllCurrenciesWithRates();

        assertEquals(1, currencies.size());
        assertEquals("USD", currencies.get(0).getCode());
        assertEquals("美元", currencies.get(0).getChineseName());
        assertEquals(BigDecimal.valueOf(50000.0), currencies.get(0).getRate());
    }

    @Test
    void testGetCurrencyByCodeWithRate() {
        Currency usdCurrency = new Currency();
        usdCurrency.setCode("USD");
        usdCurrency.setChineseName("美元");
        when(currencyRepository.findById("USD")).thenReturn(Optional.of(usdCurrency));
        when(coindeskService.fetchCurrentPrice()).thenReturn(Optional.of(mockCoindeskResponse()));

        Optional<CurrencyInfo> currency = currencyService.getCurrencyByCodeWithRate("USD");

        assertTrue(currency.isPresent());
        assertEquals("USD", currency.get().getCode());
        assertEquals(BigDecimal.valueOf(50000.0), currency.get().getRate());
    }

    @Test
    void testCreateCurrency() {
        CurrencyDto dto = new CurrencyDto();
        dto.setCode("TWD");
        dto.setChineseName("新台幣");

        Currency twd = new Currency();
        twd.setCode("TWD");
        twd.setChineseName("新台幣");

        when(currencyRepository.save(any(Currency.class))).thenReturn(twd);

        Currency created = currencyService.createCurrency(dto);

        assertEquals("TWD", created.getCode());
        assertEquals("新台幣", created.getChineseName());
        verify(currencyRepository).save(any(Currency.class));
    }

    @Test
    void testUpdateCurrency() {
        CurrencyDto dto = new CurrencyDto();
        dto.setChineseName("新台幣(更新)");

        Currency twd = new Currency();
        twd.setCode("TWD");
        twd.setChineseName("新台幣");

        when(currencyRepository.findById("TWD")).thenReturn(Optional.of(twd));
        when(currencyRepository.save(any(Currency.class))).thenAnswer(i -> i.getArguments()[0]);

        Optional<Currency> updated = currencyService.updateCurrency("TWD", dto);

        assertTrue(updated.isPresent());
        assertEquals("新台幣(更新)", updated.get().getChineseName());
        verify(currencyRepository).findById("TWD");
        verify(currencyRepository).save(any(Currency.class));
    }

    @Test
    void testDeleteCurrency() {
        when(currencyRepository.existsById("TWD")).thenReturn(true);
        doNothing().when(currencyRepository).deleteById("TWD");

        boolean deleted = currencyService.deleteCurrency("TWD");

        assertTrue(deleted);
        verify(currencyRepository).existsById("TWD");
        verify(currencyRepository).deleteById("TWD");
    }
}