# Design Patterns Used in NorthHaul

This document outlines the software design patterns and architectural principles utilized in the NorthHaul Freight Logistics Management System. By adhering to these industry-standard patterns, the application ensures high maintainability, scalability, and code readability.

---

## 1. Model-View-Controller (MVC) Pattern
**Context:** The overarching architectural pattern of the application.
*   **Model:** The domain entities (e.g., `Shipment`, `Driver`, `Truck`) mapped to the database using JPA/Hibernate.
*   **View:** The frontend static assets (`dashboard.html`, `driver.html`) which consume the REST APIs.
*   **Controller:** The Spring `@RestController` classes (e.g., `ShipmentController`, `DispatchController`) that handle incoming HTTP requests, route them to services, and return JSON responses.

## 2. Dependency Injection (DI) / Inversion of Control (IoC)
**Context:** Managing object lifecycles and dependencies.
*   **Implementation:** Handled by the Spring Framework. Instead of classes manually creating their dependencies using the `new` keyword, Spring injects them at runtime. 
*   **Example:** We use Constructor Injection (facilitated by Lombok's `@RequiredArgsConstructor`) in our controllers and services to inject repositories and other services. This makes the code loosely coupled and highly testable (as seen with our Mockito tests).

## 3. Repository Pattern (DAO)
**Context:** Data Access Layer abstraction.
*   **Implementation:** Provided by Spring Data JPA. The repository pattern separates the logic that retrieves data from the underlying database from the business logic.
*   **Example:** `ShipmentRepository`, `UserRepository`. The business services interact with these interfaces without needing to know the underlying SQL queries or database specifics.

## 4. Data Transfer Object (DTO) Pattern
**Context:** Transferring data between the client (frontend) and the server (backend).
*   **Implementation:** We separate our database Entities from the objects we expose via our APIs. 
*   **Example:** `CreateShipmentRequest`, `ShipmentResponse`. This prevents over-posting attacks, hides sensitive database structure, and allows the API payload to differ from the exact database schema.

## 5. Builder Pattern
**Context:** Object construction.
*   **Implementation:** Facilitated by Lombok's `@Builder` annotation.
*   **Example:** When creating a new `Shipment` or `User`, instead of using a constructor with a dozen parameters (which is prone to errors), we use a fluent builder API: 
    ```java
    User.builder()
        .name("John")
        .email("john@driver.com")
        .role(UserRole.DRIVER)
        .build();
    ```

## 6. Singleton Pattern
**Context:** Ensuring only one instance of a class exists across the application.
*   **Implementation:** Managed automatically by the Spring IoC Container.
*   **Example:** Every `@Service` (like `ShipmentService`) and `@Repository` in the NorthHaul application is instantiated exactly once as a Singleton bean when the application starts. All incoming requests share these stateless instances, heavily optimizing memory usage.

## 7. Facade Pattern (Conceptual)
**Context:** Simplifying complex subsystem interactions.
*   **Implementation:** The Service Layer acts as a facade.
*   **Example:** When `DispatchController` requests a shipment to be assigned, it calls `DispatchService.assignDriver()`. The `DispatchService` acts as a facade that orchestrates interactions between the `ShipmentRepository`, `DriverRepository`, `TruckRepository`, and `AuditService` behind the scenes, keeping the Controller exceptionally clean.
