# CQRS & Event Sourcing Microservices

Système distribué de gestion de commandes basé sur une architecture micro-services pilotée par les événements
(**Event Sourcing** et **CQRS**).

**Stack :** Spring Boot 3, Spring Cloud, Axon Framework, Axon Server, MySQL, Kafka / Kafka Streams, React, Docker.

## Micro-services

| Service | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Eureka |
| config-service | 8888 | Configuration centralisée |
| gateway-service | 8080 | Point d'entrée et validation des JWT |
| auth-service | 8085 | Authentification (Spring Security + JWT) |
| customer-service | 8081 | Clients (CQRS / ES) |
| inventory-service | 8082 | Catégories et produits (CQRS / ES) |
| order-service | 8083 | Commandes (CQRS / ES), publication des commandes sur Kafka |
| analytics-service | 8084 | Kafka Streams : nombre et total des commandes par fenêtre de 5 s |
| frontend | 3000 | Application React |

Chaque service métier est découpé en une partie **command** (agrégats Axon) et une partie **query** (projections MySQL).

## Lancer le projet

Prérequis : Docker Desktop.

```bash
docker compose up -d --build
```

Ouvrir ensuite http://localhost:3000 et se connecter avec `admin / admin123` ou `user / user123`.

| Outil | URL |
|---|---|
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Config Server | http://localhost:8888/order-service/default |

Pour charger des données de démonstration (optionnel) :

```bash
node scripts/seed-demo-data.mjs
```

Pour arrêter le système :

```bash
docker compose down
```

## Captures d'écran

| | |
|---|---|
| ![](screenshots/02-dashboard-kafka-streams.png) | ![](screenshots/05-orders.png) |
| ![](screenshots/06-event-store-order.png) | ![](screenshots/09-eureka.png) |
