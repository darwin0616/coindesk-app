package com.jky.coindesk.service;

import com.jky.coindesk.dto.coindesk.CoindeskResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RateSyncTask {

    private static final Logger logger = LoggerFactory.getLogger(RateSyncTask.class);

    @Autowired
    private CoindeskService coindeskService;

    // Run every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void syncRates() {
        logger.info("Syncing currency rates...");
        Optional<CoindeskResponse> response = coindeskService.fetchCurrentPrice();
        if (response.isPresent()) {
            logger.info("Successfully synced currency rates: {}", response.get());
        } else {
            logger.warn("Failed to sync currency rates.");
        }
    }
}
