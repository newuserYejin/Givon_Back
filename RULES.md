# RULES

## Architecture Rules

- Keep the application layered as `Controller -> Service -> Mapper(XML)`.
- Keep REST endpoints under `/api/**`.
- Use MyBatis XML mapping only. Do not use annotation-based SQL.
- Keep package roots under `com.example.app`.
- Keep configuration classes inside `config`.
- Keep request/response models inside `dto`.
- Keep persistence entities inside `domain`.

## Code Rules

- Use Java 17 compatible code.
- Prefer small, explicit methods.
- Do not put SQL in controllers or services.
- Validate request payloads with Bean Validation.
- Return clear HTTP status codes for not found and validation failures.

## Domain Rules

- This repository represents a donation platform.
- Primary flow: institution request -> admin validation (`NEED_MAPPING`) -> donation -> order -> delivery -> receipt.
- The initial scaffold only implements a basic `User` CRUD foundation, but the structure must support the donation flow later.

## MyBatis Rules

- Mapper interfaces must be scanned with `@MapperScan`.
- XML files must live under `src/main/resources/mappers`.
- Prefer snake_case columns in SQL and camelCase fields in Java.

## API Rules

- CORS must allow `http://localhost:3000`.
- Server port must be `8080`.
- Keep controller paths resource-oriented and predictable.

## DTO Rules

- Do not expose domain entities directly in API responses.
- Use separate Request and Response DTOs.
- Controllers must only communicate via DTOs.

## Service Rules

- Business logic must be implemented in Service layer.
- Controllers must not contain business logic.
- Services must orchestrate Mapper calls and handle transactions.

## Transaction Rules

- Use @Transactional in Service layer for write operations.
- Do not manage transactions in Controller or Mapper.

## Exception Rules

- Use global exception handling (@ControllerAdvice).
- Return consistent error response format.


## Comment Rules

* Add a one-line comment above each class and major method
* Comments must be written in Korean
* Describe the purpose of the class or method clearly and concisely

Example:

// 사용자 목록을 조회하는 서비스 메서드
public List<UserResponseDto> findAll() { ... }

## SQL Rules

SQL execution must NOT be performed by AI or application.  
Only provide executable SQL scripts.

요구사항:

- 테이블 생성/수정/삭제 SQL 제공
- INSERT/UPDATE 샘플 데이터 제공 가능
- 각 SQL 위에 반드시 주석으로 설명 추가
- 어떤 기능인지 명확하게 설명할 것
- MySQL 기준으로 작성

Mapper XML과 연결되는 구조를 고려해서 SQL 작성

예시:

-- 사용자 테이블 생성
CREATE TABLE user (...);

## Security Rules

- Use Spring Security for authentication and authorization
- Use JWT-based authentication (no session-based login)
- Passwords must be encoded using BCryptPasswordEncoder
- Protect API endpoints using role-based authorization
- Public endpoints must be explicitly allowed in SecurityConfig

## Role Rules

- Supported roles:
  - DONOR (default user)
  - ORGANIZATION
  - ADMIN

- UI and API behavior must differ based on role
- Role is stored in User entity

## API Response Rules

- All responses must follow a consistent structure:
  {
    "success": true,
    "data": {},
    "message": ""
  }

- Error responses must also follow same structure
