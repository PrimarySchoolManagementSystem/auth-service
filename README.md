# Auth Service - Primary School Management System

## Project Overview
The **Auth Service** is a microservice responsible for authentication and authorization within the Primary School Management System. It provides user registration, login, JWT token generation, profile updates, and password reset functionalities. It also integrates with the **User Service** using **Feign Client** to fetch student-related information.

---

## Features
- **User Registration** with email, username, and password
- **Login** using email or username or studentNumber with JWT authentication
- **JWT Token Generation** for secure API access
- **Profile Management** (update email and password)
- **Password Reset** via token-based emails
- **Feign Client Integration** with User Service for student lookup
- Spring Security for authentication and authorization

---

## Technologies
- Java 21
- Spring Boot 3.5x
- Spring Security
- Spring Data JPA
- Spring Cloud OpenFeign
- MySQL
- JWT (io.jsonwebtoken)
- Lombok

---

## Installation

1. **Clone the repository**

```bash
git clone <repository-url>
cd authService
```

2. **Configure MySQL database**

Update src/main/resources/application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/kudzanai_primary_auth
spring.datasource.username=root
spring.datasource.password=your-password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

3. **Build the project**

mvn clean install

4. **Run the service**

mvn spring-boot:run