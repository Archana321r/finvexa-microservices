# Finvexa – Banking Microservices Platform

A banking microservices system built with **Java 21**, **Spring Boot 3.5.13**, and **Spring Cloud Gateway**, implementing distributed request tracing (X-Correlation-ID), inter-service validation via RestClient, and RFC 7807 ProblemDetail global exception handling.

## Architecture Overview
- **pi-gateway (:8080)**: Single entry point, routes /accounts/** to :8081 and /transactions/** to :8082, logs HTTP method, URI, processing time, and propagates X-Correlation-ID.
- **ccount-service (:8081)**: Manages bank accounts (POST /accounts, GET /accounts/{id}, GET /accounts/{id}/balance, PUT /accounts/{id}/status) backed by H2 (ccountdb).
- **	ransaction-service (:8082)**: Processes DEBIT/CREDIT transactions (POST /transactions, GET /transactions/{id}, GET /transactions/account/{id}) with real-time account validation via RestClient, backed by H2 (	ransactiondb).

## How to Run
1. cd account-service && ./mvnw spring-boot:run (Port 8081)
2. cd transaction-service && ./mvnw spring-boot:run (Port 8082)
3. cd api-gateway && ./mvnw spring-boot:run (Port 8080)
