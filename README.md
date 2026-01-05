# TP26 - Microservices Observable & Resilient

**Auteur:** Zineb  
**Date:** Janvier 2026

---

## Description
Architecture microservices avec observabilite (Actuator) et resilience (Resilience4j).

### Services
| Service | Port | Description |
|---------|------|-------------|
| **MySQL** | 3306 | Base de donnees avec volume persistant |
| **pricing-service** | 8082 | Service de tarification (peut simuler des pannes) |
| **book-service-1** | 8081 | Instance 1 du service livre |
| **book-service-2** | 8083 | Instance 2 du service livre |
| **book-service-3** | 8084 | Instance 3 du service livre |

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                       Docker Network                         │
│                                                              │
│  ┌──────────────┐                                           │
│  │    MySQL     │ ◄────────────────────────────┐            │
│  │   (3306)     │                              │            │
│  └──────────────┘                              │            │
│                                                │            │
│  ┌──────────────┐    ┌─────────────────────────┴──────────┐ │
│  │   Pricing    │    │         Book Service               │ │
│  │   (8082)     │◄───│  Instance 1 (8081)                 │ │
│  │              │    │  Instance 2 (8083)                 │ │
│  │ (peut fail)  │    │  Instance 3 (8084)                 │ │
│  └──────────────┘    │                                    │ │
│                      │  + Retry + CircuitBreaker          │ │
│                      │  + Fallback si pricing down        │ │
│                      └────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## Fonctionnalites

### Actuator (Observabilite)
- `/actuator/health` - Etat du service
- `/actuator/health/liveness` - Probe liveness
- `/actuator/health/readiness` - Probe readiness

### Resilience4j
- **Retry**: 3 tentatives avec 300ms entre chaque
- **Circuit Breaker**: Coupe apres 50% d'echecs sur 10 appels
- **Fallback**: Prix = 0.0 si pricing-service est down

### Multi-instances
- 3 instances de book-service partagent la meme DB
- Verrou pessimiste DB pour eviter les conflits de stock

## Commandes

### Demarrer tout
```bash
docker compose up -d --build
```

### Verifier les services
```bash
# Health checks
curl http://localhost:8082/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health

# Identifier les instances
curl http://localhost:8081/api/debug/instance
curl http://localhost:8083/api/debug/instance
curl http://localhost:8084/api/debug/instance
```

### Tester les fonctionnalites

#### Creer un livre
```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Dune","author":"Herbert","stock":3}'
```

#### Lire les livres (depuis differentes instances)
```bash
curl http://localhost:8081/api/books
curl http://localhost:8083/api/books
curl http://localhost:8084/api/books
```

#### Emprunter un livre
```bash
curl -X POST http://localhost:8081/api/books/1/borrow
curl -X POST http://localhost:8083/api/books/1/borrow
curl -X POST http://localhost:8084/api/books/1/borrow
# 4e emprunt = erreur 409 (stock epuise)
curl -X POST http://localhost:8083/api/books/1/borrow
```

### Tester la resilience

#### Arreter pricing-service
```bash
docker compose stop pricing-service
```

#### Emprunter (fallback active, price=0.0)
```bash
curl -X POST http://localhost:8081/api/books/1/borrow
```

#### Relancer pricing-service
```bash
docker compose start pricing-service
```

### Arreter
```bash
docker compose down      # Garde les donnees MySQL
docker compose down -v   # Supprime aussi les donnees
```

## Points cles

| Concept | Explication |
|---------|-------------|
| **Profiles** | `dev` = H2 (memoire), `docker` = MySQL |
| **Wait Strategy** | `depends_on: condition: service_healthy` |
| **Verrou DB** | `@Lock(PESSIMISTIC_WRITE)` pour multi-instances |
| **Fallback** | Prix = 0 si pricing down (pas de crash) |
| **Volume MySQL** | Donnees persistees apres redemarrage |

# Demo
![alt text](image.png)
![alt text](image-1.png)
![alt text](image-2.png)
![alt text](image-3.png)