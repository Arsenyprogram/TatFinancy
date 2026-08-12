# Tat Finance Tracker

Personal finance application for managing accounts, transactions, categories and budgets.

The project is built with Spring Boot and PostgreSQL and focuses on practical financial workflows: transaction tracking, budget control, currency conversion and user account management.

## Features

- user registration and authentication with Spring Security;
- account creation, archiving and deletion;
- category management with custom icons;
- transaction creation, editing and deletion;
- transaction filtering by category, type and date;
- recent transactions by account;
- budget creation and management;
- email notifications when a budget approaches its limit;
- currency-rate retrieval and caching;
- editable user profile;
- server-side UI with Thymeleaf.

## Tech stack

- Java 17
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- Thymeleaf
- MapStruct
- Spring Mail
- Maven
- Lombok
- HTML / CSS / JavaScript

## Project structure

```text
src/main/java/com/example/TatFinance
├── config        # Application and security configuration
├── controller    # MVC controllers
├── dto           # Data transfer objects
├── entity        # JPA entities
├── enums         # Domain enums
├── exception     # Application exceptions
├── form          # Web request forms
├── mapper        # MapStruct mappers
├── repository    # Spring Data repositories
├── security      # Authentication / authorization support
└── service       # Business logic
```

## Main routes

- `/` — home page
- `/signUp` — registration
- `/signIn` — login
- `/profile` — user profile
- `/accounts` — accounts
- `/categories` — categories
- `/transactions` — transactions
- `/transactions/create` — create a transaction
- `/budgets` — budgets
- `/budgets/create` — create a budget

## Running locally

### Requirements

- JDK 17+
- PostgreSQL

### 1. Clone the repository

```bash
git clone https://github.com/Arsenyprogram/TatFinancy.git
cd TatFinancy
```

### 2. Create a PostgreSQL database

```sql
CREATE DATABASE tat_finance;
```

### 3. Configure environment variables

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/tat_finance
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

USERNAME_EMAIL=your_email@gmail.com
USERNAME_PASSWORD=your_app_password
```

### 4. Build and run

```bash
./mvnw clean package
./mvnw spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

## Architecture

The project follows a conventional layered Spring application structure:

```text
HTTP request
    ↓
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

DTOs and forms isolate web-layer input from persistence models, while MapStruct is used for object mapping and Spring Security handles authentication and authorization.

## Security

Secrets such as database passwords and SMTP credentials should be provided through environment variables or local configuration files excluded from Git. Real credentials must never be committed to the repository.

## Further improvements

Useful next steps for evolving the project toward a more production-oriented backend:

- integration tests for repository and service layers;
- Testcontainers with PostgreSQL;
- Docker Compose for repeatable local infrastructure;
- centralized error handling;
- automated CI checks;
- application metrics and structured logging.
