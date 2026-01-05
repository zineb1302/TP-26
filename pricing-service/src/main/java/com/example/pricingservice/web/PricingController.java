package com.example.pricingservice.web;

import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Controleur REST pour les prix des livres
 * Peut simuler des pannes pour tester la resilience
 * @author Zineb - TP26
 */
@RestController
@RequestMapping("/api/prices")
public class PricingController {

    @GetMapping("/{bookId}")
    public double price(@PathVariable long bookId,
                        @RequestParam(name = "fail", defaultValue = "false") boolean fail) {

        // 1) Panne forcee pour tests de resilience
        if (fail) {
            throw new IllegalStateException("Pricing down (forced)");
        }

        // 2) Panne aleatoire 30% pour simuler instabilite reseau
        if (ThreadLocalRandom.current().nextInt(100) < 30) {
            throw new IllegalStateException("Random failure - service instable");
        }

        // 3) Calcul du prix (formule simple)
        return 50.0 + (bookId % 10) * 5.0;
    }

    @GetMapping("/health-check")
    public String healthCheck() {
        return "Pricing Service OK - Zineb TP26";
    }
}
