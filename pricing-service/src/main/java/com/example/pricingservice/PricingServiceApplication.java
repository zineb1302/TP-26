package com.example.pricingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service de tarification pour les livres
 * @author Zineb - TP26 Observable & Resilient
 */
@SpringBootApplication
public class PricingServiceApplication {

    public static void main(String[] args) {
        System.out.println("=== Demarrage du Service Pricing ===");
        SpringApplication.run(PricingServiceApplication.class, args);
        System.out.println("=== Service Pricing actif sur le port 8082 ===");
    }
}
