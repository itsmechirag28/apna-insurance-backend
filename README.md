# Apna Insurance - Life Insurance Portal Backend

Centralized **Life Insurance Management Portal** backend built with **Java 17**, **Spring Boot 4.2.0**, **PostgreSQL**, **Spring JDBC (`JdbcTemplate`)**, **Stateless JWT Authentication**, and **JUnit 5 / Mockito**.

## Prerequisites on New Device
1. **Java JDK 17** (`java -version`)
2. **Apache Maven 3.9+** (`mvn -version`)
3. **PostgreSQL 14+** running on `localhost:5432`

## Quick Setup & Run Instructions

### 1. Create PostgreSQL Databases & Load Schema
```bash
psql -U postgres -c "CREATE DATABASE apna_insurance;"
psql -U postgres -c "CREATE DATABASE apna_insurance_test;"
psql -U postgres -d apna_insurance -f src/main/resources/schema.sql
```
*(Update `src/main/resources/application.properties` and `src/test/resources/application-test.properties` if your PostgreSQL username/password differs from `postgres` / `postgres`.)*

### 2. Run JUnit 5 Unit & Integration Tests
```bash
mvn clean test
```

### 3. Start the Backend Application
```bash
mvn spring-boot:run
```
The server starts on `http://localhost:8080`.

### 4. Default Admin Login
On first startup, `AdminSeedConfig` creates a default Admin account:
- **Email:** `admin@apnainsurance.com`
- **Password:** `Admin@123`
- **Login Endpoint:** `POST http://localhost:8080/api/auth/login`
