package com.jky.coindesk.service;

import com.jky.coindesk.dto.FormattedCoindeskResponse;
import com.jky.coindesk.dto.coindesk.*;
import com.jky.coindesk.entity.Currency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceServiceTest {

    @Mock
    private CoindeskService coindeskService;

    @Mock
    private CurrencyService currencyService;

    @InjectMocks
    private PriceService priceService;

    @Test
    void testGetFormattedPriceInfo() {
        // Mock Coindesk Response
        CoindeskResponse mockCoindeskResponse = new CoindeskResponse();
        Time time = new Time();
        time.setUpdatedISO("2023-10-27T10:00:00+00:00");
        mockCoindeskResponse.setTime(time);

        Bpi bpi = new Bpi();
        BpiDetail usd = new BpiDetail();
        usd.setCode("USD");
        usd.setRateFloat(BigDecimal.valueOf(50000.0));
        BpiDetail gbp = new BpiDetail();
        gbp.setCode("GBP");
        gbp.setRateFloat(BigDecimal.valueOf(40000.0));
        BpiDetail eur = new BpiDetail();
        eur.setCode("EUR");
        eur.setRateFloat(BigDecimal.valueOf(45000.0));
        bpi.setUsd(usd);
        bpi.setGbp(gbp);
        bpi.setEur(eur);
        mockCoindeskResponse.setBpi(bpi);

        when(coindeskService.fetchCurrentPrice()).thenReturn(Optional.of(mockCoindeskResponse));

        // Mock Currency Data
        Currency usdCurrency = new Currency();
        usdCurrency.setCode("USD");
        usdCurrency.setChineseName("美元");
        Currency gbpCurrency = new Currency();
        gbpCurrency.setCode("GBP");
        gbpCurrency.setChineseName("英鎊");
        
        when(currencyService.getAllCurrencies()).thenReturn(List.of(usdCurrency, gbpCurrency));

        // Execute
        Optional<FormattedCoindeskResponse> formattedResponseOpt = priceService.getFormattedPriceInfo();

        // Verify
        assertTrue(formattedResponseOpt.isPresent());
        FormattedCoindeskResponse formattedResponse = formattedResponseOpt.get();

        assertEquals("2023/10/27 10:00:00", formattedResponse.getUpdateTime());
        assertEquals(3, formattedResponse.getCurrencies().size());

        assertEquals("美元", formattedResponse.getCurrencies().get("USD").getChineseName());
        assertEquals(BigDecimal.valueOf(50000.0), formattedResponse.getCurrencies().get("USD").getRate());
        
        assertEquals("英鎊", formattedResponse.getCurrencies().get("GBP").getChineseName());
        assertEquals("N/A", formattedResponse.getCurrencies().get("EUR").getChineseName()); // Not in our DB
    }
}
