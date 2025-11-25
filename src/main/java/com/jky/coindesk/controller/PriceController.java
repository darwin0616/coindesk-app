package com.jky.coindesk.controller;

import com.jky.coindesk.dto.FormattedCoindeskResponse;
import com.jky.coindesk.service.PriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    @Autowired
    private PriceService priceService;

    @GetMapping("/formatted")
    public ResponseEntity<FormattedCoindeskResponse> getFormattedPrices() {
        return priceService.getFormattedPriceInfo()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
