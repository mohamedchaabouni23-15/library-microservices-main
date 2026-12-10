# Library Management — Spring Cloud Microservices

A distributed library management system built with **Spring Boot 4** and **Spring Cloud**.
It is split into **5 microservices**: 3 infrastructure services (Config Server, Eureka discovery, API Gateway) and 2 business services, each with **its own database** (MongoDB and MySQL), communicating over HTTP with **OpenFeign**.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F) ![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0-6DB33F) ![MongoDB](https://img.shields.io/badge/MongoDB-NoSQL-47A248) ![MySQL](https://img.shields.io/badge/MySQL-SQL-4479A1)

## Architecture

```mermaid
flowchart TB
    client([Client: browser / Postman]) --> gw

    subgraph infra[Infrastructure]
        gw[proxy-service<br/>API Gateway · 8083]
        eureka[discovery-service<br/>Eureka · 8761]
        config[Config-server<br/>Spring Cloud Config · 8888<br/>Git-backed: MyConfig]
    end

    subgraph business[Business services]
        emprunt[emprunt-service · 8081<br/>Loans]
        livre[livre-service · 8082<br/>Books]
    end

    gw -->|routes by service name| emprunt
    gw -->|routes by service name| livre
    emprunt -->|OpenFeign · HTTP/JSON| livre
    emprunt --- mysql[(MySQL<br/>empruntdb)]
    livre --- mongo[(MongoDB<br/>livredb)]

    emprunt -. registers .-> eureka
    livre -. registers .-> eureka
    gw -. discovers services .-> eureka
    config -. serves configuration at startup .-> gw & eureka & emprunt & livre
```

| Service | Role | Port | Database | Key annotation |
|---|---|---|---|---|
| `Config-server` | Centralized configuration (local Git repo `MyConfig`) | 8888 | — | `@EnableConfigServer` |
| `discovery-service` | Service registry (Netflix Eureka) | 8761 | — | `@EnableEurekaServer` |
| `proxy-service` | API Gateway (Spring Cloud Gateway, WebFlux) — single entry point, routes built automatically from Eureka | 8083 | — | `@EnableDiscoveryClient` |
| `livre-service` | Book catalogue and stock (copies available) | 8082 | MongoDB | `@EnableDiscoveryClient` |
| `emprunt-service` | Loans: borrow / return a book | 8081 | MySQL | `@EnableFeignClients` |

## Features

- **Full CRUD** on books (`/livres`) and loans (`/emprunts`).
- **Inter-service communication with OpenFeign**: creating a loan calls `livre-service` to check that the book exists and decrement its stock; returning a loan increments it again. No URL or port is hard-coded: Feign resolves `livre-service` through Eureka.
- **Custom exceptions + global error handling** (`@ControllerAdvice`): `404 Not Found` (unknown book or loan), `409 Conflict` (no copy left, loan already returned), `503 Service Unavailable` (book service down).
- **Swagger / OpenAPI documentation** on each business service (springdoc-openapi).
- **Centralized configuration**: every service reads its port, database and Eureka settings from the Config Server at startup.
- **Dynamic routing**: the gateway creates one route per service registered in Eureka (discovery locator).
- **Seed data**: 4 books loaded into MongoDB at startup (`DataLoader`), 3 loans inserted into MySQL (`data.sql`).

## Tech stack

Java 21 · Spring Boot 4.2 · Spring Cloud 2026.0 (Config, Netflix Eureka, Gateway, OpenFeign) · Spring Data MongoDB · Spring Data JPA / Hibernate · MySQL · MongoDB · springdoc-openapi (Swagger UI) · Maven (multi-module)

## Getting started

### Prerequisites

- JDK 21 or newer
- MySQL on `localhost:3306` (user `root`, empty password — e.g. XAMPP)
- MongoDB on `localhost:27017`
- Maven is optional: each service ships with the Maven wrapper (`mvnw`)

### 1. Initialize the configuration repository (once)

The Config Server reads its files from a **local Git repository**. After cloning, turn the `MyConfig` folder into one:

```bash
cd Config-server/src/main/resources/MyConfig
git init
git add .
git commit -m "Initial configuration"
cd -
```

### 2. Start the services — in this order

| # | Service | Command (from the service folder) |
|---|---|---|
| 0 | MySQL + MongoDB | start them first |
| 1 | `Config-server` | `./mvnw spring-boot:run` |
| 2 | `discovery-service` | `./mvnw spring-boot:run` |
| 3 | `livre-service` | `./mvnw spring-boot:run` |
| 4 | `emprunt-service` | `./mvnw spring-boot:run` |
| 5 | `proxy-service` | `./mvnw spring-boot:run` |

On Windows, use `mvnw.cmd spring-boot:run`, or run each `*Application` class from IntelliJ IDEA.

### 3. Try it

| What | URL |
|---|---|
| Eureka dashboard | http://localhost:8761 |
| Books through the gateway | http://localhost:8083/livre-service/livres |
| Loans through the gateway | http://localhost:8083/emprunt-service/emprunts |
| Loan with full book details (Feign) | http://localhost:8083/emprunt-service/emprunts/1/details |
| Swagger UI — books | http://localhost:8082/swagger-ui.html |
| Swagger UI — loans | http://localhost:8081/swagger-ui.html |
| Configuration served to a service | http://localhost:8888/livre-service/default |

## API overview

**livre-service** — `/livres`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/livres` | List all books |
| GET | `/livres/{id}` | Get one book (404 if unknown) |
| POST | `/livres` | Create a book (201) |
| PUT | `/livres/{id}` | Update a book |
| DELETE | `/livres/{id}` | Delete a book (204) |
| PUT | `/livres/{id}/emprunter` | Take one copy out of stock (409 if none left) |
| PUT | `/livres/{id}/retourner` | Put one copy back in stock |

**emprunt-service** — `/emprunts`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/emprunts` | List all loans |
| GET | `/emprunts/{id}` | Get one loan (404 if unknown) |
| GET | `/emprunts/livre/{livreId}` | All loans of a given book |
| GET | `/emprunts/{id}/details` | Loan + full book data fetched with OpenFeign |
| POST | `/emprunts` | Borrow a book (checks the book via Feign: 404 / 409) |
| PUT | `/emprunts/{id}/retour` | Return a book (409 if already returned) |
| DELETE | `/emprunts/{id}` | Delete a loan |

Example — borrow a book:

```bash
curl -X POST http://localhost:8083/emprunt-service/emprunts \
     -H "Content-Type: application/json" \
     -d '{"livreId": 2, "nomEmprunteur": "Yessine"}'
```

## Project structure

```
.
├── pom.xml                 # parent Maven project (multi-module)
├── Config-server/          # Spring Cloud Config Server
│   └── src/main/resources/MyConfig/   # one .properties file per service
├── discovery-service/      # Eureka server
├── proxy-service/          # Spring Cloud Gateway
├── livre-service/          # books — MongoDB
│   └── web/ model/ repository/ exception/ config/
└── emprunt-service/        # loans — MySQL + OpenFeign client
    └── web/ model/ repository/ exception/ client/ dto/
```

## Context

Academic project — *Distributed Applications Development* module, 3rd year Computer Science (GLSI), IIT Sfax, 2026.

**Author:** Mouhamed Yessine Louati — [LinkedIn](https://www.linkedin.com/in/yessine-louati-047254330/) · [GitHub](https://github.com/louatiyessine)
