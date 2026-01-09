# Todo Application

A RESTful Todo application built with Spring Boot 4.0.1 and Java 25.

## Features

- RESTful API for managing todo items
- MySQL database with JPA/Hibernate persistence
- Automatic database schema creation and updates
- Clean MVC architecture with proper layer separation

## Prerequisites

Before running this application, ensure you have the following installed:

- **Java 25** - [Download JDK 25](https://www.oracle.com/java/technologies/downloads/#java25)
- **Maven** (included via Maven Wrapper) - No system Maven required
- **MySQL 8.0+** - [Download MySQL](https://dev.mysql.com/downloads/mysql/)
  - Ensure MySQL server is running on `localhost:3306`
  - Default configuration uses `root` user with empty password
  - Update credentials in `src/main/resources/application.properties` if needed

## Project Structure

```
src/main/java/com/skirja/todo/
├── controller/          REST API endpoints
├── service/            Business logic layer
├── repository/         Data access layer (JPA)
├── model/              JPA entities
├── dto/                Data Transfer Objects
├── exception/          Global exception handlers
└── config/             Configuration beans

src/main/resources/
├── application.properties   Application configuration
└── schema.sql              Database schema reference (documentation)
```

## Database Setup

The application uses MySQL with automatic database creation:

**Configuration** (`src/main/resources/application.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todo_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

**How it works:**
1. The database `todo_db` is automatically created on first run
2. Hibernate creates/updates tables based on `@Entity` classes
3. Schema changes are handled automatically with `ddl-auto=update`

**Manual setup (optional):**
```sql
CREATE DATABASE todo_db;
```

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd spring-boot/todo
```

### 2. Configure Database

Ensure MySQL is running. The default configuration connects to:
- Host: `localhost:3306`
- Database: `todo_db` (auto-created)
- Username: `root`
- Password: (empty)

**To change credentials**, edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build the Application

```bash
./mvnw clean compile
```

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

The following REST endpoints are available (once implemented):

### Todo Items

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/todos` | Get all todo items |
| GET | `/api/todos/{id}` | Get a specific todo by ID |
| POST | `/api/todos` | Create a new todo |
| PUT | `/api/todos/{id}` | Update an existing todo |
| DELETE | `/api/todos/{id}` | Delete a todo |
| PATCH | `/api/todos/{id}/complete` | Mark todo as completed |

### Example Request

```bash
# Create a new todo
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot","description":"Build a REST API"}'

# Get all todos
curl http://localhost:8080/api/todos

# Get todo by ID
curl http://localhost:8080/api/todos/1

# Update todo
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot","description":"Build a REST API","completed":true}'

# Delete todo
curl -X DELETE http://localhost:8080/api/todos/1
```

## Testing

Run all tests:
```bash
./mvnw test
```

Run a specific test:
```bash
./mvnw test -Dtest=TodoControllerTest
```

Run a specific test method:
```bash
./mvnw test -Dtest=TodoControllerTest#testCreateTodo
```

## Development

### Build Commands

| Command | Description |
|---------|-------------|
| `./mvnw clean compile` | Clean and compile the project |
| `./mvnw spring-boot:run` | Run the application |
| `./mvnw clean package` | Create JAR file |
| `./mvnw test` | Run all tests |

### Project Architecture

The application follows standard Spring MVC architecture:

```
Controller (REST Layer)
    ↓
Service (Business Logic)
    ↓
Repository (Data Access)
    ↓
Database (MySQL)
```

**Key Design Principles:**
- Constructor injection for all dependencies
- Interface segregation (service interfaces + implementations)
- Single responsibility per class
- Proper exception handling with `@ControllerAdvice`
- DTOs for API request/response
- Entity validation with `@Valid`

## Dependencies

Key dependencies (see `pom.xml` for full list):
- `spring-boot-starter-web` - REST API, embedded Tomcat
- `spring-boot-starter-data-jpa` - JPA/Hibernate ORM
- `spring-boot-starter-validation` - Request validation
- `mysql-connector-j` - MySQL JDBC driver
- `spring-boot-starter-test` - Testing support (JUnit 5)

## Troubleshooting

### Database Connection Issues

**Error:** `CommunicationsException: Communications link failure`

**Solution:**
1. Ensure MySQL server is running: `sudo systemctl status mysql`
2. Verify credentials in `application.properties`
3. Check MySQL is listening on port 3306: `netstat -an | grep 3306`

### Hibernate Table Creation Issues

**Error:** `Table 'todo_db.todo_items' doesn't exist`

**Solution:**
1. Verify `spring.jpa.hibernate.ddl-auto=update` in `application.properties`
2. Check `@Entity` annotations are correct
3. Look for Hibernate SQL logs to see DDL statements

### Port Already in Use

**Error:** `Port 8080 was already in use`

**Solution:**
1. Change port in `application.properties`:
   ```properties
   server.port=8081
   ```
2. Or kill process using port 8080:
   ```bash
   lsof -ti:8080 | xargs kill -9
   ```

## License

This project is licensed under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
