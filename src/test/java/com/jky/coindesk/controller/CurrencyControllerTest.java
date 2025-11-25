package com.jky.coindesk.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jky.coindesk.dto.CurrencyDto;
import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.entity.Currency;
import com.jky.coindesk.service.CurrencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CurrencyController.class)
class CurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrencyService currencyService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllCurrencies() throws Exception {
        CurrencyInfo usd = CurrencyInfo.builder()
                .code("USD").chineseName("美元").rate(BigDecimal.valueOf(50000.0))
                .build();
        when(currencyService.getAllCurrenciesWithRates()).thenReturn(List.of(usd));

        mockMvc.perform(get("/api/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("USD"))
                .andExpect(jsonPath("$[0].rate").value(50000.0));
    }

    @Test
    void testGetCurrencyByCode() throws Exception {
        CurrencyInfo usd = CurrencyInfo.builder()
                .code("USD").chineseName("美元").rate(BigDecimal.valueOf(50000.0))
                .build();
        when(currencyService.getCurrencyByCodeWithRate("USD")).thenReturn(Optional.of(usd));

        mockMvc.perform(get("/api/currencies/USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("USD"))
                .andExpect(jsonPath("$.rate").value(50000.0));
    }

    @Test
    void testCreateCurrency() throws Exception {
        CurrencyDto dto = new CurrencyDto();
        dto.setCode("TWD");
        dto.setChineseName("新台幣");

        Currency twd = new Currency();
        twd.setCode("TWD");
        twd.setChineseName("新台幣");

        when(currencyService.getCurrencyByCode("TWD")).thenReturn(Optional.empty());
        when(currencyService.createCurrency(any(CurrencyDto.class))).thenReturn(twd);

        mockMvc.perform(post("/api/currencies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("TWD"));
    }

    @Test
    void testUpdateCurrency() throws Exception {
        CurrencyDto dto = new CurrencyDto();
        dto.setCode("USD");
        dto.setChineseName("美金");

        Currency usd = new Currency();
        usd.setCode("USD");
        usd.setChineseName("美金");

        when(currencyService.updateCurrency(eq("USD"), any(CurrencyDto.class))).thenReturn(Optional.of(usd));

        mockMvc.perform(put("/api/currencies/USD")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chineseName").value("美金"));
    }

    @Test
    void testDeleteCurrency() throws Exception {
        when(currencyService.deleteCurrency("USD")).thenReturn(true);

        mockMvc.perform(delete("/api/currencies/USD"))
                .andExpect(status().isNoContent());
    }
}