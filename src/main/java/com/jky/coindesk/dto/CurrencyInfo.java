package com.jky.coindesk.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CurrencyInfo {
    private String code;
    private String chineseName;
    private BigDecimal rate;
}
