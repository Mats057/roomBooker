# 🏢 Room Booker API

Room management and reservation system built with **Spring Boot** and **PostgreSQL**.

## 📋 About the Project

Room Booker is a complete REST API for managing rooms and reservations, featuring:
- User registration and management
- Room registration and management
- Reservation system with conflict validation
- Room availability control
- Reservation cancellation

## 🚀 Technologies

- **Java 25**
- **Spring Boot**
  - Spring Data JPA
  - Spring Web
  - Spring Validation
  - Spring Transactions
- **PostgreSQL** - Relational database
- **Lombok** - Boilerplate reduction
- **SpringDoc OpenAPI** - Automatic API documentation
- **JUnit 5** - Testing framework
- **Mockito** - Mocks for unit tests
- **Maven** - Dependency management

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/alura/roomBooker/
│   │   ├── config/           # Configuration (OpenAPI)
│   │   ├── controllers/      # REST Endpoints
│   │   ├── dtos/            # Data Transfer Objects
│   │   ├── enums/           # Enumerations
│   │   ├── exceptions/      # Exception handling
│   │   ├── models/          # JPA Entities
│   │   ├── repositories/    # JPA Interfaces
│   │   └── services/        # Business logic
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/alura/roomBooker/
        ├── controllers/     # Unit tests
        └── services/        # Unit tests
```

## 🏗️ Architecture

The project follows a layered architecture:

### **Controllers** 
Responsible for receiving HTTP requests and returning appropriate responses.
- Input validation via Bean Validation
- Conversion between DTOs and Entities

### **Services**
Contain the application's business logic.
- Transaction management with `@Transactional`
- Business rule validations
- Race condition prevention

### **Repositories**
Interface with the database using Spring Data JPA.
- Custom queries
- Existence verification methods

### **Models**
JPA entities representing database tables.
- `User` - System users
- `Room` - Available rooms
- `Reservation` - Completed reservations

## 🔧 Configuration

### Prerequisites

- Java
- Maven
- PostgreSQL
- Docker (optional)

### Environment Variables

Configure the following variables for database connection:

```bash
DB_URL=jdbc:postgresql://localhost:5433/roombooker
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

### Run the Application

```bash
# Build
./mvnw clean install

# Run
./mvnw spring-boot:run
```

The application will be available at: `http://localhost:8080`

## 📚 API Documentation

Interactive API documentation is available via **Swagger UI**:

```
http://localhost:8080/swagger-ui.html
```

JSON documentation:
```
http://localhost:8080/api-docs
```

## 🔗 Endpoints

### Users (`/api/v1/users`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users` | List all users (paginated) |
| GET | `/api/v1/users/{id}` | Get user by ID |
| POST | `/api/v1/users` | Create new user |
| PUT | `/api/v1/users/{id}` | Update user |
| DELETE | `/api/v1/users/{id}` | Delete user |

### Rooms (`/api/v1/rooms`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/rooms` | List all rooms (paginated) |
| GET | `/api/v1/rooms/{id}` | Get room by ID |
| POST | `/api/v1/rooms` | Create new room |
| PUT | `/api/v1/rooms/{id}` | Update room |
| DELETE | `/api/v1/rooms/{id}` | Deactivate room |

### Reservations (`/api/v1/reservations`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/reservations` | List all reservations (paginated) |
| GET | `/api/v1/reservations/{id}` | Get reservation by ID |
| POST | `/api/v1/reservations` | Create new reservation |
| PUT | `/api/v1/reservations/{id}` | Update reservation |
| PATCH | `/api/v1/reservations/{id}/cancel` | Cancel reservation |

## 🧪 Tests

The project has **complete test coverage**:

### Test Coverage

- ✅ **Unit Tests** (Services): 30 tests
  - ReservationServiceTest: 11 tests
  - RoomServiceTest: 9 tests
  - UserServiceTest: 10 tests

- ✅ **Unit Tests** (Controllers): 34 tests
  - ReservationControllerTest: 12 tests
  - RoomControllerTest: 11 tests
  - UserControllerTest: 11 tests

**Total: 64 tests**

## 🔒 Validations and Business Rules

### Users
- Email must be unique
- Email must have valid format
- Name cannot be blank

### Rooms
- Name must be unique
- Capacity cannot be negative
- Inactive rooms cannot receive reservations

### Reservations
- Cannot have time conflicts in the same room
- Room must be active
- Start date must be before end date
- User and room must exist

## ⚡ Technical Features

### Transactions
Implementation of `@Transactional` to ensure:
- **Atomicity** in write operations
- **Isolation** between concurrent transactions
- Data **Consistency**
- Prevention of **race conditions**

### Exception Handling
Global handler with standardized responses:
- `400 Bad Request` - Invalid data
- `404 Not Found` - Resource not found
- `409 Conflict` - Integrity violation
- `500 Internal Server Error` - Unexpected errors

### Pagination
All listing endpoints support pagination:
- `page` - Page number (default: 0)
- `size` - Page size (default: 10)