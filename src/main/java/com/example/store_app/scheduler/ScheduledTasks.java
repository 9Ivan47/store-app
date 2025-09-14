package com.example.store_app.scheduler;

import com.example.store_app.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasks {

    private final ProductService productService;

    @Scheduled(fixedRate = 30 * 60 * 1000) // каждые 30 минут
    public void syncProducts() {
        log.info("Starting scheduled product synchronization...");
        try {
            productService.syncProducts();
            log.info("Product synchronization completed successfully");
        } catch (Exception e) {
            log.error("Error during product synchronization: {}", e.getMessage());
        }
    }
}