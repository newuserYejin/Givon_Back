# Architecture

## Overview

This project is a Spring Boot 3.x REST API foundation for a donation platform.

The initial implementation focuses on a basic `User` CRUD flow and establishes the conventions needed for later donation-domain features.

## Package Layout

- `com.example.app.config`
- `com.example.app.controller`
- `com.example.app.service`
- `com.example.app.mapper`
- `com.example.app.domain`
- `com.example.app.dto`

## Layer Responsibilities

### Controller

- Accept HTTP requests
- Validate request payloads
- Delegate to service layer
- Return HTTP responses

### Service

- Apply business rules
- Orchestrate mapper calls
- Convert between domain objects and DTOs

### Mapper

- Define persistence operations
- Use MyBatis XML for SQL
- Avoid business logic

### Domain

- Hold persistence-oriented model objects
- Represent data that moves between service and mapper

### DTO

- Hold request and response payloads
- Keep API contracts separate from database models

### Config

- Configure CORS
- Configure MyBatis
- Handle API exceptions

## Donation Flow Support

The system is designed to support this future workflow:

1. Institution request
2. Admin verification and `NEED_MAPPING` decision
3. Donation creation
4. Order creation
5. Delivery tracking
6. Receipt confirmation

The current `User` CRUD scaffolding keeps the codebase ready for additional domain objects such as institutions, donations, orders, deliveries, and receipts.

## Database Convention

- Use snake_case column names
- Use camelCase Java field names
- Keep XML result maps explicit when the mapping is not trivial

## Request/Response Convention

- Keep request DTOs minimal and validated
- Keep response DTOs stable and API-oriented
- Do not expose mapper entities directly from controllers

## State Flow

### ItemRequest

* PENDING_REVIEW → NEED_MAPPING → APPROVED → REJECTED

### Donation

* PENDING → PAID → CANCELLED

### Order

* ORDERED → SHIPPED → DELIVERED → CONFIRMED

## API Convention

- Use resource-based paths: /api/{resource}
- Use plural nouns (e.g., /api/users)
- Use HTTP methods semantically:
  - GET: read
  - POST: create
  - PUT/PATCH: update
  - DELETE: remove

## Transaction Management

- Transactions must be handled in the Service layer using @Transactional
- Controllers and Mappers must not manage transactions

## Request/Response Convention

- All API responses must use DTOs
- Do not expose domain entities directly
- Use consistent response structure:
  - success: boolean
  - data: payload
  - error: message (if failed)

- Authentication system uses Spring Security + JWT
- User authentication flow: signup → login → token issuance → authorization
- Database layer uses MyBatis XML only