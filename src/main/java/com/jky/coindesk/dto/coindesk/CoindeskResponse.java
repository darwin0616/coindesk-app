package com.jky.coindesk.dto.coindesk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CoindeskResponse {
    private Time time;
    private String disclaimer;
    private String chartName;
    private Bpi bpi;
}
