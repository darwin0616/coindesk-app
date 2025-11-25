package com.jky.coindesk.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CurrencyDto {
    @NotBlank(message = "Currency code cannot be blank")
    private String code;

    @NotBlank(message = "Chinese name cannot be blank")
    private String chineseName;
}
