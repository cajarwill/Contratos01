# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.4 contract management system (Sistema de Gestión de Contratos) with Google Sheets integration. The application manages contracts, tracks budget execution, generates alerts, and handles associated orders.

## Key Architecture

### Layered Architecture
- **Controllers** (REST API layer): Handle HTTP requests and responses
- **Services** (Business logic layer): Implement business rules and validation
- **Repositories** (Data access layer): Abstract data persistence (currently in-memory for MVP)
- **DTOs**: Data transfer objects for inter-layer communication

### Core Entities
- **Contracts**: Main entity with budget tracking, execution percentages, and lifecycle management
- **Orders**: Associated with contracts, validated against available budget
- **Alerts**: Auto-generated based on contract deadlines and budget thresholds
- **Dashboard**: Aggregated statistics and metrics

### Google Sheets Integration
The system integrates with Google Sheets API to read/write contract data:
- Sheet name: `'CONTRATOS 2025'`
- Requires `credentials.json` in `src/main/resources/credentials/`
- Service checks availability before operations
- Configuration in `application.yml` under `google.sheets.id`

## Development Commands

### Build and Run
```bash
# Clean and compile
mvn clean compile

# Run the application
mvn spring-boot:run

# Package as JAR
mvn clean package

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Testing
```bash
# Run all tests (when implemented)
mvn test

# Run specific test class
mvn test -Dtest=ClassName
```

### Profiles
- **local**: Development profile (port 8080)
- **demo**: Demo profile (port 8081)

## Key Configuration

### Application Profiles
- Default active profile: `local`
- Ports: 8080 (local), 8081 (demo)

### Google Sheets Setup
- Sheet ID configured in `application.yml`
- Credentials required in `src/main/resources/credentials/credentials.json`
- Service availability check before operations

### Alert Configuration
- Days before expiration warning: 30 days
- Low budget threshold: 20% remaining

## Important Technical Details

### Scheduled Tasks
- Alert generation runs automatically every 24 hours
- Uses `@EnableScheduling` in main application class
- Implementation in `AlertServiceImpl` with `@Scheduled` annotation

### Data Validation
- Budget validation for orders against contract available funds
- Date format: dd/MM/yyyy
- Contract states: ACTIVO, FINALIZADO, CANCELADO
- Order states: PENDIENTE, ENTREGADO, CANCELADO

### Exception Handling
- Global exception handler in `config/GlobalExceptionHandler.java`
- Centralized error responses for API consistency

## Project Structure
```
src/main/java/com/gestion/contratos/
├── controller/          # REST endpoints
├── service/            # Business logic (interface + implementation pattern)
├── repository/         # Data access (currently InMemoryContractRepository)
├── dto/               # Data transfer objects with Lombok builders
├── config/            # Configuration classes
└── ContratosApplication.java  # Main class with @EnableScheduling
```

## Dependencies
- Spring Boot Web Starter
- Spring Boot Thymeleaf (for frontend templates)
- Google Sheets API v4
- Google Auth Library OAuth2
- Lombok (for boilerplate reduction)
- Spring Boot DevTools
- Spring Boot Test Starter

## Development Notes
- Uses Java 24 with Spring Boot 3.5.4
- In-memory data storage (MVP phase)
- CORS enabled for development
- Lombok requires annotation processing
- No test files currently exist in the project