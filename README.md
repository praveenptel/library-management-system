# Library Management System

A comprehensive REST API for managing a library's book inventory with asynchronous wishlist notifications. Built with **Spring Boot 4.0.2** and **Java 21**.

## Features

### Core Functionality
- ✅ **Complete CRUD Operations** for books
- ✅ **Advanced Search** with partial matching (title/author)
- ✅ **Flexible Filtering** by author, year, and availability status
- ✅ **Pagination** support for all list endpoints
- ✅ **Input Validation** (ISBN format, valid years, no duplicates)
- ✅ **Soft Deletes** for audit trail

### Advanced Features
- ✅ **Asynchronous Wishlist Notifications** - When a book's status changes from "Borrowed" to "Available", the system automatically notifies all users who have wishlisted that book
- ✅ **Thread Pool Management** - Notifications processed in background without blocking API responses
- ✅ **Comprehensive Error Handling** with meaningful error messages
- ✅ **API Documentation** with OpenAPI/Swagger
- ✅ **H2 In-Memory Database** for easy testing and development

## Tech Stack

- **Java 21** - Latest LTS version
- **Spring Boot 4.0.2** - Application framework
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database
- **Lombok** - Boilerplate code reduction
- **SpringDoc OpenAPI** - API documentation
- **Maven** - Build tool

## API Endpoints

### Book Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/books` | Create a new book |
| GET | `/api/v1/books/{id}` | Get book by ID |
| GET | `/api/v1/books` | Get all books (paginated) |
| PUT | `/api/v1/books/{id}` | Update book details |
| PATCH | `/api/v1/books/{id}/status` | Update book status only |
| DELETE | `/api/v1/books/{id}` | Soft delete a book |

### Search & Filter

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/books/search?query={query}` | Search by title or author |
| GET | `/api/v1/books/search/title?title={title}` | Search by title |
| GET | `/api/v1/books/search/author?author={author}` | Search by author |
| GET | `/api/v1/books/filter?author={author}&year={year}&status={status}` | Filter by multiple criteria |
| GET | `/api/v1/books/author/{author}` | Get books by author |
| GET | `/api/v1/books/year/{year}` | Get books by published year |
| GET | `/api/v1/books/status/{status}` | Get books by availability status |

### Wishlist Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/wishlist` | Add book to wishlist |
| DELETE | `/api/v1/wishlist/books/{bookId}/users/{userId}` | Remove from wishlist |
| GET | `/api/v1/wishlist/users/{userId}` | Get user's wishlist |
| GET | `/api/v1/wishlist/books/{bookId}` | Get book's wishlist |
| GET | `/api/v1/wishlist/check?bookId={bookId}&userId={userId}` | Check if wishlisted |
| GET | `/api/v1/wishlist/books/{bookId}/count` | Get total wishlist count |
| GET | `/api/v1/wishlist/books/{bookId}/active-count` | Get active (non-notified) count |

### Additional Endpoints

| Endpoint | Description |
|----------|-------------|
| `/swagger-ui.html` | Swagger UI documentation |
| `/api-docs` | OpenAPI JSON specification |
| `/h2-console` | H2 Database console |
| `/actuator/health` | Health check endpoint |

## Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.8+

### Running the Application

1. **Clone and navigate to the project:**
```bash
cd library-management-system
```

2. **Build the project:**
```bash
mvn clean install
```

3. **Run the application:**
```bash
mvn spring-boot:run
```

4. **Access the application:**
- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

### H2 Database Console
- JDBC URL: `jdbc:h2:mem:librarydb`
- Username: `sa`
- Password: (leave empty)

## Example Requests

### Create a Book
```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "978-0132350884",
    "publishedYear": 2008,
    "description": "A Handbook of Agile Software Craftsmanship",
    "genre": "Technology"
  }'
```

### Get All Books (Paginated)
```bash
curl "http://localhost:8080/api/v1/books?page=0&size=5&sortBy=title&sortDir=asc"
```

### Search Books
```bash
curl "http://localhost:8080/api/v1/books/search?query=Rowling"
```

### Update Book Status (Triggers Async Notifications)
```bash
curl -X PATCH http://localhost:8080/api/v1/books/2/status \
  -H "Content-Type: application/json" \
  -d '{"status": "AVAILABLE"}'
```

### Add to Wishlist
```bash
curl -X POST http://localhost:8080/api/v1/wishlist \
  -H "Content-Type: application/json" \
  -d '{
    "bookId": 2,
    "userId": 201,
    "userEmail": "user201@example.com"
  }'
```

### Filter Books
```bash
curl "http://localhost:8080/api/v1/books/filter?author=Rowling&status=AVAILABLE"
```

## Async Notification Flow

When a book's status is updated from `BORROWED` to `AVAILABLE`:

1. API immediately returns success response
2. Background task finds all users who wishlisted the book
3. Notification messages are prepared for each user
4. Users are marked as notified in the database
5. All processing happens asynchronously without blocking the API

**Sample Log Output:**
```
Book status updated from BORROWED to AVAILABLE
Book became available. Triggering async wishlist notifications.
Starting async notification processing for book: To Kill a Mockingbird (ID: 2)
Found 3 users to notify for book: To Kill a Mockingbird
Notification prepared for user_id: 101 - Book [To Kill a Mockingbird] is now available.
Notification prepared for user_id: 102 - Book [To Kill a Mockingbird] is now available.
Notification prepared for user_id: 103 - Book [To Kill a Mockingbird] is now available.
Completed notification processing for book: To Kill a Mockingbird. Notified 3 users.
```

## Project Structure

```
library-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/library/
│   │   │   ├── LibraryManagementApplication.java
│   │   │   ├── config/
│   │   │   │   └── AsyncConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── BookController.java
│   │   │   │   └── WishlistController.java
│   │   │   ├── dto/
│   │   │   │   ├── ApiResponse.java
│   │   │   │   ├── BookDTOs.java
│   │   │   │   └── WishlistDTOs.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── LibraryException.java
│   │   │   ├── model/
│   │   │   │   ├── Book.java
│   │   │   │   └── Wishlist.java
│   │   │   ├── repository/
│   │   │   │   ├── BookRepository.java
│   │   │   │   └── WishlistRepository.java
│   │   │   ├── service/
│   │   │   │   ├── BookService.java
│   │   │   │   └── WishlistService.java
│   │   │   └── async/
│   │   │       └── WishlistNotificationService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
│       └── java/com/library/
├── pom.xml
└── README.md
```

## Validation Rules

- **ISBN**: Must be valid ISBN-10 or ISBN-13 format
- **Published Year**: Must be between 1000 and 2100
- **Title**: Required, max 200 characters
- **Author**: Required, max 100 characters
- **Duplicate ISBN**: Not allowed
- **Wishlist**: Only allowed for books that are borrowed or reserved

## Error Handling

The API returns consistent error responses:

```json
{
  "success": false,
  "message": "Book with ISBN '978-0743273565' already exists",
  "timestamp": "2024-01-15T10:30:00",
  "status": 409,
  "path": "/api/v1/books"
}
```

## Future Enhancements

- [ ] Email notification integration (SendGrid/AWS SES)
- [ ] Redis caching for popular queries
- [ ] JWT authentication and authorization
- [ ] Rate limiting
- [ ] Docker containerization
- [ ] Kubernetes deployment
- [ ] ELK stack for logging
- [ ] Prometheus and Grafana monitoring

## License

This project is created for educational purposes as part of a coding interview preparation.

## Author

Created for Library Management System Interview Challenge
