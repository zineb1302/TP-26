package com.example.bookservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client HTTP vers pricing-service avec resilience
 * Retry + CircuitBreaker + Fallback
 * @author Zineb - TP26
 */
@Component
public class PricingClient {

    private final RestTemplate rest;
    private final String baseUrl;

    public PricingClient(RestTemplate rest,
                         @Value("${pricing.base-url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    @Retry(name = "pricing")
    @CircuitBreaker(name = "pricing", fallbackMethod = "fallbackPrice")
    public double getPrice(long bookId) {
        String url = baseUrl + "/api/prices/" + bookId;
        Double price = rest.getForObject(url, Double.class);
        return price == null ? 0.0 : price;
    }

    // Fallback: meme signature + Throwable
    public double fallbackPrice(long bookId, Throwable ex) {
        System.out.println("Fallback active pour livre " + bookId + " : " + ex.getMessage());
        return 0.0; // Prix par defaut si pricing-service est down
    }
}
