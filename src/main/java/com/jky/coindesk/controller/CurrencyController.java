package com.jky.coindesk.controller;

import com.jky.coindesk.dto.CurrencyDto;
import com.jky.coindesk.dto.CurrencyInfo;
import com.jky.coindesk.entity.Currency;
import com.jky.coindesk.service.CurrencyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    @Autowired
    private CurrencyService currencyService;

    @GetMapping
    public List<CurrencyInfo> getAllCurrencies() {
        return currencyService.getAllCurrenciesWithRates();
    }

    @GetMapping("/{code}")
    public ResponseEntity<CurrencyInfo> getCurrencyByCode(@PathVariable String code) {
        return currencyService.getCurrencyByCodeWithRate(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Currency> createCurrency(@Valid @RequestBody CurrencyDto currencyDto) {
        if (currencyService.getCurrencyByCode(currencyDto.getCode()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Currency createdCurrency = currencyService.createCurrency(currencyDto);
        return new ResponseEntity<>(createdCurrency, HttpStatus.CREATED);
    }

    @PutMapping("/{code}")
    public ResponseEntity<Currency> updateCurrency(@PathVariable String code, @Valid @RequestBody CurrencyDto currencyDto) {
        // We don't want to update the rate, so we use the original updateCurrency method
        return currencyService.updateCurrency(code, currencyDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteCurrency(@PathVariable String code) {
        if (currencyService.deleteCurrency(code)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}