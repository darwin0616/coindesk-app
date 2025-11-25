package com.jky.coindesk.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class CoindeskService {

    private static final Logger logger = LoggerFactory.getLogger(CoindeskService.class);
    private static final String COINDESK_API_URL = "https://api.coindesk.com/v1/bpi/currentprice.json";

    @Autowired
    private RestTemplate restTemplate;

    public Optional<CoindeskResponse> fetchCurrentPrice() {
        try {
            CoindeskResponse response = restTemplate.getForObject(COINDESK_API_URL, CoindeskResponse.class);
            return Optional.ofNullable(response);
        } catch (RestClientException e) {
            logger.error("Failed to call Coindesk API, falling back to mock data.", e);
            return getMockData();
        }
    }

    private Optional<CoindeskResponse> getMockData() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String mockData = getMockJson();
            CoindeskResponse response = objectMapper.readValue(mockData, CoindeskResponse.class);
            return Optional.of(response);
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse mock Coindesk data.", e);
            return Optional.empty();
        }
    }
    
    private String getMockJson() {
        return """
                {
                  "time": {
                    "updated": "Aug 3, 2022 20:25:00 UTC",
                    "updatedISO": "2022-08-03T20:25:00+00:00",
                    "updateduk": "Aug 3, 2022 at 21:25 BST"
                  },
                  "disclaimer": "This data was produced from the CoinDesk Bitcoin Price Index (USD). Non-USD currency data converted using hourly conversion rate from openexchangerates.org",
                  "chartName": "Bitcoin",
                  "bpi": {
                    "USD": {
                      "code": "USD",
                      "symbol": "&#36;",
                      "rate": "23,342.0112",
                      "description": "United States Dollar",
                      "rate_float": 23342.0112
                    },
                    "GBP": {
                      "code": "GBP",
                      "symbol": "&pound;",
                      "rate": "19,504.3978",
                      "description": "British Pound Sterling",
                      "rate_float": 19504.3978
                    },
                    "EUR": {
                      "code": "EUR",
                      "symbol": "&euro;",
                      "rate": "22,738.5269",
                      "description": "Euro",
                      "rate_float": 22738.5269
                    }
                  }
                }""";
    }

}
