package com.jky.coindesk.service;

import com.jky.coindesk.dto.coindesk.Bpi;
import com.jky.coindesk.dto.coindesk.BpiDetail;
import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoindeskServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private CoindeskService coindeskService;

    private static final String COINDESK_API_URL = "https://api.coindesk.com/v1/bpi/currentprice.json";

    @Test
    void testFetchCurrentPrice_Success() {
        CoindeskResponse mockResponse = new CoindeskResponse();
        Bpi bpi = new Bpi();
        BpiDetail usd = new BpiDetail();
        usd.setCode("USD");
        usd.setRateFloat(BigDecimal.valueOf(50000.0));
        bpi.setUsd(usd);
        mockResponse.setBpi(bpi);

        when(restTemplate.getForObject(COINDESK_API_URL, CoindeskResponse.class)).thenReturn(mockResponse);

        Optional<CoindeskResponse> response = coindeskService.fetchCurrentPrice();

        assertTrue(response.isPresent());
        assertEquals(BigDecimal.valueOf(50000.0), response.get().getBpi().getUsd().getRateFloat());
    }

    @Test
    void testFetchCurrentPrice_ApiFailure_FallbackToMock() {
        when(restTemplate.getForObject(COINDESK_API_URL, CoindeskResponse.class)).thenThrow(new RestClientException("API is down"));

        Optional<CoindeskResponse> response = coindeskService.fetchCurrentPrice();

        assertTrue(response.isPresent());
        // Verify with data from the hardcoded mock JSON
        assertEquals("Bitcoin", response.get().getChartName());
        assertEquals(new BigDecimal("23342.0112"), response.get().getBpi().getUsd().getRateFloat());
    }
}
