# NorthHaul Architecture

## 1. System Overview
NorthHaul Freight Logistics Management System is built as a monolithic web application using the Java Spring Boot framework. The application provides a centralized platform for managing shipments, dispatching drivers, and tracking delivery status.

## 2. Technology Stack
- **Backend Framework**: Java 17, Spring Boot 3.4.1
- **Web Layer**: Spring Web MVC (REST APIs and static file serving)
- **Data Access**: Spring Data JPA / Hibernate
- **Database**: MySQL
- **Security**: Spring Security with JWT (JSON Web Tokens)
- **Frontend**: Vanilla HTML5, CSS3, and JavaScript (served statically via Spring Boot from `src/main/resources/static`)
- **API Documentation**: Swagger / OpenAPI 3.0
- **File Storage**: Local File System (`./uploads/pod`) for Proof of Delivery images

## 3. Core Architecture
The system follows a standard 3-tier architecture:
1. **Presentation Layer (Frontend)**: Standard HTML/JS running in the browser, calling backend REST APIs to perform operations.
2. **Business/Service Layer (Backend)**: Controllers (`@RestController`), Services (`@Service`), and Configuration classes handling the business logic, security, and validations.
3. **Data Layer**: Repositories (`@Repository`) and Entities (`@Entity`) interacting with the MySQL database via Hibernate.

## 4. Key Design Decisions
- **Monolithic Design**: Chosen for simplicity, easy deployment, and fast development cycles suitable for the current team size and project requirements.
- **Stateless Authentication**: Uses JWT to avoid session state on the server, making it easier to scale and integrate with potential future mobile applications.
- **Local File Storage**: POD (Proof of Delivery) files are stored directly on the server's filesystem for simplicity, avoiding immediate dependency on cloud object storage like AWS S3.
- **Relational Data Model**: Employs MySQL with structured schemas (`Shipment`, `Driver`, `Truck`, `User`, `DeliveryStop`) linked via foreign keys to maintain strong data integrity. Primary keys use standard auto-incrementing `Long` integers.

## 5. Project Structure
- `src/main/java/com/northhaul/controller`: REST API endpoints
- `src/main/java/com/northhaul/service`: Business logic
- `src/main/java/com/northhaul/entity`: JPA Database entities
- `src/main/java/com/northhaul/repository`: Database access interfaces
- `src/main/java/com/northhaul/config`: Security and application configurations
- `src/main/resources/static`: Frontend HTML, CSS, and JS files
- `src/main/resources/application.properties`: Configuration properties (DB, JWT, etc.)

## 6. Deployment
The application compiles into an executable JAR file (`mvn clean package`) that runs on a standard Java Virtual Machine (JVM). It requires a running instance of MySQL on the configured port.
