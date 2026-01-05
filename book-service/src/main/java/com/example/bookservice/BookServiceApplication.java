package com.example.bookservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service de gestion des livres avec resilience
 * @author Zineb - TP26 Observable & Resilient
 */
@SpringBootApplication
public class BookServiceApplication {

    public static void main(String[] args) {
        System.out.println("=== Demarrage du Service Book ===");
        SpringApplication.run(BookServiceApplication.class, args);
        System.out.println("=== Service Book actif sur le port 8081 ===");
    }
}
