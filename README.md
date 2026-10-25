# Saga Pattern Microservices

This repository contains microservices demonstrating the **Saga Pattern** architecture built with Spring Boot and Spring Cloud.

## Services Architecture

- **saga-eureka-server**: Eureka Service Discovery Registry
- **saga-gateway**: Spring Cloud API Gateway
- **saga-security-service**: Authentication and Authorization Service
- **saga-orderservice**: Order Management Service (Saga Coordinator / Participant)
- **saga-payment-service**: Payment Processing Service
- **saga-inventory**: Product Inventory Management Service
- **saga-affablebean-backend**: AffableBean E-Commerce Backend Service
- **saga-affablebean-ui**: Web UI Frontend Application

## Prerequisites

- Java 17+ (or Java 21)
- Maven / Gradle
- MySQL / PostgreSQL (or configured databases)
- Apache Kafka / RabbitMQ (if message broker is configured)

## Getting Started

1. Start **saga-eureka-server** first.
2. Start **saga-gateway** and **saga-security-service**.
3. Start the core business services: **saga-inventory**, **saga-payment-service**, **saga-orderservice**, **saga-affablebean-backend**.
4. Start **saga-affablebean-ui**.
