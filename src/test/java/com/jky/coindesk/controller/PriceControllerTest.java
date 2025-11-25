package com.jky.coindesk.controller;

import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.dto.FormattedCoindeskResponse;
import com.jky.coindesk.service.PriceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PriceController.class)
class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PriceService priceService;

    @Test
    void testGetFormattedPrices() throws Exception {
        CurrencyInfo usdInfo = CurrencyInfo.builder()
                .code("USD")
                .chineseName("美元")
                .rate(BigDecimal.valueOf(50000.0))
                .build();
        
        FormattedCoindeskResponse mockResponse = FormattedCoindeskResponse.builder()
                .updateTime("2023/10/27 10:00:00")
                .currencies(Map.of("USD", usdInfo))
                .build();
        
        when(priceService.getFormattedPriceInfo()).thenReturn(Optional.of(mockResponse));

        mockMvc.perform(get("/api/prices/formatted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updateTime").value("2023/10/27 10:00:00"))
                .andExpect(jsonPath("$.currencies.USD.code").value("USD"))
                .andExpect(jsonPath("$.currencies.USD.chineseName").value("美元"))
                .andExpect(jsonPath("$.currencies.USD.rate").value(50000.0));
    }

    @Test
    void testGetFormattedPrices_NotFound() throws Exception {
        when(priceService.getFormattedPriceInfo()).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/prices/formatted"))
                .andExpect(status().isNotFound());
    }
}
