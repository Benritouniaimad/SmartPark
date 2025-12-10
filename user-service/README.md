# User Service Microservice

A Spring Boot 3.3.x microservice for managing users and roles with gRPC support.

## Tech Stack

- **Java**: 17
- **Spring Boot**: 3.3.5
- **Database**: PostgreSQL
- **Build Tool**: Maven
- **Key Dependencies**:
  - Spring Data JPA
  - Spring Web
  - Spring Validation
  - Spring Actuator
  - Flyway (Database Migration)
  - Lombok
  - MapStruct
  - gRPC Server

## Project Structure

```
src/main/java/org/smartpark/userservice/
├── controller/           # REST Controllers
├── domain/
│   ├── dto/             # Data Transfer Objects
│   └── entity/          # JPA Entities
├── grpc/                # gRPC Services
├── mapper/              # MapStruct Mappers
├── repository/          # Spring Data JPA Repositories
└── service/             # Business Logic
    └── impl/
```

## Configuration

Edit `src/main/resources/application.properties`:

- **Server Port**: 8091
- **gRPC Port**: 9091
- **Database**: PostgreSQL (user_db)
- **Default Credentials**: postgres/postgres (change in production!)

## Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE user_db;
```

2. Flyway will automatically create tables on first run:
   - `users` - User accounts
   - `role` - User roles
   - `user_role` - Many-to-many relationship

## Building the Project

```bash
./mvnw clean install
```

## Running the Application

```bash
./mvnw spring-boot:run
```

Or run the JAR:
```bash
java -jar target/user-service-0.0.1-SNAPSHOT.jar
```

## API Endpoints

### REST API (Port 8091)

- `POST /api/users` - Create a new user
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users` - Get all users
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `POST /api/users/{userId}/roles/{roleId}` - Add role to user
- `DELETE /api/users/{userId}/roles/{roleId}` - Remove role from user

### gRPC API (Port 9091)

- `GetUserById` - Retrieve user by ID

## Sample Request

### Create User
```json
POST /api/users
Content-Type: application/json

{
  "email": "john.doe@example.com",
  "password": "password123",
  "nom": "Doe",
  "prenom": "John",
  "telephone": "+33612345678",
  "roleIds": [1, 2]
}
```

## Default Roles

The system comes with 3 pre-configured roles:
1. ROLE_USER
2. ROLE_ADMIN
3. ROLE_MODERATOR

## Notes

- Passwords are stored in plain text (implement encryption for production!)
- Email must be unique
- All timestamp fields are auto-generated
- Phone number validation uses international format
