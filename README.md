# Todo App

A modern, full-featured Todo application with a beautiful bento-grid UI, built with Spring Boot and Tailwind CSS.

## Features

- **User Authentication** - JWT-based authentication with login/register
- **Todo Management** - Full CRUD operations with title, description, priority, due date
- **Categories** - Organize todos with color-coded categories
- **Priority Levels** - Low, Medium, High with visual indicators
- **Filter & Sort** - Filter by status/priority/category, sort by date/priority/title
- **Modern UI** - Bento-grid layout inspired by Linear/Notion
- **Dark Mode** - Toggle between light and dark themes
- **Progress Tracking** - Visual circular progress indicator
- **Completion Animations** - Confetti celebration when completing tasks
- **Mobile Responsive** - Works great on all screen sizes

## Tech Stack

### Backend
- **Java 25** - Programming language
- **Spring Boot 4.0.1** - Application framework
- **Spring Security 6** - Security & authentication
- **Spring Data JPA** - Database ORM
- **MySQL 8.0+** - Database
- **JWT (JJWT 0.12.5)** - Token-based authentication
- **Lombok** - Reduce boilerplate code
- **Hibernate** - JPA implementation

### Frontend
- **Thymeleaf** - Server-side template engine
- **Tailwind CSS** - Utility-first CSS framework (via CDN)
- **Vanilla JavaScript** - No framework dependencies
- **Heroicons** - Icon set (inline SVGs)

## Prerequisites

Before running this application, ensure you have the following installed:

- **Java 25** - [Download JDK 25](https://www.oracle.com/java/technologies/downloads/#java25)
- **MySQL 8.0+** - [Download MySQL](https://dev.mysql.com/downloads/mysql/)
  - Ensure MySQL server is running on `localhost:3306`
  - Default configuration uses `root` user with empty password

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd spring-boot/todo
```

### 2. Configure Database

The default configuration connects to:
- Host: `localhost:3306`
- Database: `todo_db` (auto-created)
- Username: `root`
- Password: (empty)

**To change credentials**, edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todo_db?createDatabaseIfNotExist=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Start MySQL Server

```bash
# Linux
sudo systemctl start mysql

# macOS
brew services start mysql

# Windows
net start MySQL
```

### 4. Build the Application

```bash
./mvnw clean compile
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Build Commands

| Command | Description |
|---------|-------------|
| `./mvnw clean compile` | Clean and compile the project |
| `./mvnw spring-boot:run` | Run the application (development) |
| `./mvnw clean package` | Create executable JAR file |
| `./mvnw test` | Run all tests |
| `./mvnw test -Dtest=ClassName` | Run specific test class |

## Running the Packaged Application

After building with `./mvnw clean package`:

```bash
java -jar target/todo-0.0.1-SNAPSHOT.jar
```

## Project Structure

```
src/main/java/com/skirja/todo/
├── controller/          REST API endpoints & web controllers
├── service/            Business logic layer
├── repository/         Data access layer (JPA)
├── entity/             JPA entities (User, Todo, Category)
├── dto/                Data Transfer Objects
├── exception/          Global exception handlers
├── security/           JWT & Security configuration
└── config/             Configuration beans

src/main/resources/
├── application.properties   Application configuration
├── templates/              Thymeleaf templates
│   ├── login.html
│   ├── register.html
│   └── dashboard.html
├── static/
│   ├── css/style.css       Custom styles
│   └── js/app.js           Shared utilities
└── schema.sql              Database schema reference
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Todos
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/todos` | Get all todos (with filters) |
| GET | `/api/todos/{id}` | Get specific todo |
| POST | `/api/todos` | Create new todo |
| PUT | `/api/todos/{id}` | Update todo |
| DELETE | `/api/todos/{id}` | Delete todo |
| PATCH | `/api/todos/{id}/toggle` | Toggle completion status |

### Categories
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | Get all categories |
| POST | `/api/categories` | Create category |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

### Query Parameters (Todos)
- `categoryId` - Filter by category ID
- `priority` - Filter by priority (LOW, MEDIUM, HIGH)
- `completed` - Filter by completion status (true/false)
- `sortBy` - Sort field (dueDate, priority, createdDate, title)

## Usage Example

### Using cURL

```bash
# Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"Password123","confirmPassword":"Password123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"john","password":"Password123"}'

# Create a todo (requires JWT token)
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"title":"Learn Spring Boot","description":"Build a REST API","priority":"HIGH"}'

# Get all todos
curl http://localhost:8080/api/todos \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Configuration

### JWT Settings

Located in `application.properties`:
```properties
app.jwt.secret=MySuperSecretKeyForJWTTokenGeneration1234567890
app.jwt.expiration=86400000
```

### Server Port

Default port is `8080`. To change:
```properties
server.port=8081
```

## Troubleshooting

### Database Connection Issues

**Error:** `CommunicationsException: Communications link failure`

**Solution:**
1. Ensure MySQL server is running
2. Verify credentials in `application.properties`
3. Check MySQL is listening on port 3306

### Port Already in Use

**Error:** `Port 8080 was already in use`

**Solution:**
```bash
# Find and kill process on port 8080
lsof -ti:8080 | xargs kill -9
```

### JWT Token Issues

If you're getting 401 Unauthorized errors:
1. Check token hasn't expired (default: 24 hours)
2. Ensure `Authorization: Bearer YOUR_TOKEN` header is set correctly
3. Verify JWT secret matches between login and validation

## License

This project is licensed under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
