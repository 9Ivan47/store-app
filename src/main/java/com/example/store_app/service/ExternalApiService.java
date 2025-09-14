package com.example.store_app.service;

import com.example.store_app.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExternalApiService {

    private final RestTemplate restTemplate;

    @Value("${external.api.url:https://fakestoreapi.com}")
    private String apiUrl;

    public List<ProductDto> fetchProducts() {
        try {
            String url = apiUrl + "/products";
            ProductDto[] products = restTemplate.getForObject(url, ProductDto[].class);
            return products != null ? Arrays.asList(products) : List.of();
        } catch (Exception e) {
            log.error("Error fetching products from external API: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch products from external API", e);
        }
    }
}