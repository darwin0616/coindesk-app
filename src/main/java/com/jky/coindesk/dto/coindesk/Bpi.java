package com.jky.coindesk.dto.coindesk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Bpi {
    @JsonProperty("USD")
    private BpiDetail usd;
    @JsonProperty("GBP")
    private BpiDetail gbp;
    @JsonProperty("EUR")
    private BpiDetail eur;
}
