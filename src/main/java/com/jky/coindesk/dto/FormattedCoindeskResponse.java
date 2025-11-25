package com.jky.coindesk.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class FormattedCoindeskResponse {
    private String updateTime;
    private Map<String, CurrencyInfo> currencies;
}
