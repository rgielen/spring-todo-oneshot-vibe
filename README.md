# Spring Boot 3 Todo Application with HTMx

A modern, full-stack todo application built with Spring Boot 3 and HTMx, demonstrating server-side rendering with minimal JavaScript and following Vertical Slice Architecture principles.

## Features

### 🎯 Core Functionality
- ✅ Create, read, update, and delete todos
- ✅ Mark todos as completed with one click
- ✅ Toggle between viewing all todos and open todos only
- ✅ Due date and time support (separate fields)
- ✅ Detailed descriptions for each todo
- ✅ Automatic timestamps (created/updated)

### 🏗️ Architecture & Tech Stack
- **Backend:** Spring Boot 3.2.2 with Java 21
- **Database:** PostgreSQL 16 with Flyway migrations
- **Frontend:** HTMx for dynamic updates without complex JavaScript
- **Templates:** Thymeleaf for server-side rendering
- **Testing:** JUnit 5, Mockito, TestContainers
- **Build:** Maven

### 🎨 User Experience
- **Progressive Enhancement:** Works without JavaScript, enhanced with HTMx
- **Partial Updates:** Only affected DOM elements refresh
- **No Page Reloads:** Seamless interactions
- **Responsive Design:** Mobile-friendly interface
- **Delete Confirmation:** Prevents accidental deletions

## Architecture

### Vertical Slice Architecture

This project follows **Vertical Slice Architecture** instead of traditional Layered Architecture:

```
com/example/todo/
├── todo/                              # Todo Feature Slice
│   ├── Todo.java                      # Entity
│   ├── TodoRepository.java            # Repository
│   ├── TodoService.java               # Service
│   ├── TodoRestController.java        # REST API
│   ├── TodoViewController.java        # HTMx/Thymeleaf Controller
│   ├── TodoRequest.java               # DTO
│   ├── TodoResponse.java              # DTO
│   └── TodoNotFoundException.java     # Exception
└── shared/                            # Only truly shared components
    └── exception/
        └── GlobalExceptionHandler.java
```

**Benefits:**
- Clear boundaries between features
- Easy to extract features into separate modules
- High cohesion - related code stays together
- Better navigation - everything for a feature in one place

See [CLAUDE.md](CLAUDE.md) for detailed architecture guidelines.

## Getting Started

### Prerequisites

- Java 21 or higher
- Docker (for PostgreSQL)
- Maven 3.9+

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd spring-todo-oneshot-vibe
   ```

2. **Start PostgreSQL**
   ```bash
   docker-compose up -d
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Web UI: http://localhost:8080
   - REST API: http://localhost:8080/api/todos

### Running Tests

```bash
# Run all tests (includes TestContainers)
mvn test

# Run with coverage
mvn verify
```

## REST API Endpoints

### Base URL: `/api/todos`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/todos` | Get all todos (query param: `showOnlyOpen=true/false`) |
| GET | `/api/todos/{id}` | Get specific todo |
| POST | `/api/todos` | Create new todo |
| PUT | `/api/todos/{id}` | Update todo |
| PATCH | `/api/todos/{id}/complete` | Mark todo as completed |
| DELETE | `/api/todos/{id}` | Delete todo |

### Example Requests

**Create Todo:**
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "topic": "Learn Spring Boot",
    "details": "Complete the tutorial",
    "dueDate": "2026-12-31",
    "dueTime": "17:00"
  }'
```

**Get All Open Todos:**
```bash
curl http://localhost:8080/api/todos?showOnlyOpen=true
```

**Complete a Todo:**
```bash
curl -X PATCH http://localhost:8080/api/todos/1/complete
```

**Delete a Todo:**
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

## HTMx Web Interface

### View Controller Endpoints

| Method | Endpoint | Returns |
|--------|----------|---------|
| GET | `/` | Main page (full HTML) |
| GET | `/todos/list?showOnlyOpen=true/false` | Todo list fragment |
| GET | `/todos/form` | Form fragment |
| POST | `/todos` | Create todo, return updated list |
| POST | `/todos/{id}/complete` | Mark completed, return updated item |
| DELETE | `/todos/{id}` | Delete todo |

### HTMx Features

- **Partial DOM Updates:** Only the affected elements are updated
- **View Toggle:** Switch between "All" and "Open Only" without page reload
- **One-Click Complete:** Button directly marks todo as done
- **Auto-Reset Form:** Form clears automatically after submission
- **Delete Confirmation:** Built-in confirmation dialog

## Database Schema

### Todos Table

```sql
CREATE TABLE todos (
    id BIGSERIAL PRIMARY KEY,
    topic VARCHAR(255) NOT NULL,
    details TEXT,
    due_date DATE,
    due_time TIME,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_todos_completed ON todos(completed);
CREATE INDEX idx_todos_due_date ON todos(due_date);
```

## Project Structure

```
spring-todo-oneshot-vibe/
├── src/
│   ├── main/
│   │   ├── java/com/example/todo/
│   │   │   ├── TodoApplication.java
│   │   │   ├── todo/                      # Todo feature slice
│   │   │   └── shared/                    # Shared components
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       ├── db/migration/              # Flyway migrations
│   │       ├── templates/                 # Thymeleaf templates
│   │       └── static/css/                # Stylesheets
│   └── test/
│       └── java/com/example/todo/
│           ├── TodoApplicationTests.java
│           └── todo/                      # Tests follow same structure
├── docker-compose.yml
├── pom.xml
├── CLAUDE.md                              # Architecture guidelines
└── README.md
```

## Configuration

### Application Profiles

- **dev** (default): Uses Docker PostgreSQL, verbose logging
- **test**: Uses H2/TestContainers for tests

### Environment Variables

Override default values via environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/tododb
export SPRING_DATASOURCE_USERNAME=todouser
export SPRING_DATASOURCE_PASSWORD=todopass
```

## Testing Strategy

### Test Layers

1. **Repository Tests** (`@DataJpaTest`)
   - Uses TestContainers with real PostgreSQL
   - Tests custom queries and entity lifecycle

2. **Service Tests** (Mockito)
   - Unit tests with mocked repository
   - Tests business logic and exception handling

3. **Controller Tests** (`@WebMvcTest`)
   - REST API: Tests JSON serialization, validation
   - View Controller: Tests Thymeleaf rendering, HTMx attributes

4. **Integration Tests** (`@SpringBootTest`)
   - Full stack with TestContainers
   - End-to-end workflows

### Running Specific Test Types

```bash
# Repository tests only
mvn test -Dtest=*RepositoryTest

# Service tests only
mvn test -Dtest=*ServiceTest

# Controller tests only
mvn test -Dtest=*ControllerTest

# Integration tests only
mvn test -Dtest=*IntegrationTest
```

## Best Practices Applied

✅ **Vertical Slice Architecture** - Organization by domain/feature
✅ **Clean Separation** - REST API and View layer separated
✅ **DTOs for API Boundary** - Domain model not exposed directly
✅ **Bean Validation** - Input validation at API entry points
✅ **Global Exception Handling** - Consistent error responses
✅ **Database Migrations** - Flyway for schema versioning
✅ **Comprehensive Testing** - Repository, Service, Controller, Integration
✅ **Environment-specific Configuration** - Profiles for dev/test
✅ **OSIV Disabled** - No lazy loading outside transaction
✅ **RESTful API Design** - Proper HTTP methods and status codes
✅ **Progressive Enhancement** - HTMx enhances base HTML
✅ **Semantic HTML** - Accessible markup

## Development Tips

### Hot Reload

For development with hot reload:

```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
```

### Database Access

Access PostgreSQL directly:

```bash
docker exec -it todo-postgres psql -U todouser -d tododb
```

### View Logs

```bash
# Application logs
mvn spring-boot:run

# PostgreSQL logs
docker logs -f todo-postgres
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License.

## Acknowledgments

- Built with [Spring Boot](https://spring.io/projects/spring-boot)
- Interactive UI powered by [HTMx](https://htmx.org/)
- Templates with [Thymeleaf](https://www.thymeleaf.org/)
- Testing with [TestContainers](https://www.testcontainers.org/)

---

**Happy coding!** 🚀
