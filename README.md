# Book Management System  v.1

A comprehensive Spring Boot REST API for managing books with full CRUD operations, advanced search functionality, and inventory management.

## Features

- **Complete CRUD Operations**: Create, Read, Update, Delete books
- **Advanced Search**: Search by title, author, genre, price range, publication year
- **Inventory Management**: Stock tracking, low stock alerts, stock updates
- **Pagination Support**: Efficient handling of large datasets
- **Data Validation**: Comprehensive input validation with meaningful error messages
- **Error Handling**: Global exception handling with detailed error responses
- **H2 Database**: In-memory database for easy development and testing
- **RESTful API**: Well-designed REST endpoints following best practices

## Technologies Used

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Web**
- **Spring Validation**
- **H2 Database**
- **Maven**
- **Java 17**

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/bookmanagement/
│   │       ├── BookManagementApplication.java
│   │       ├── controller/
│   │       │   └── BookController.java
│   │       ├── dto/
│   │       │   ├── BookRequestDTO.java
│   │       │   ├── BookResponseDTO.java
│   │       │   ├── BookSearchDTO.java
│   │       │   └── StockUpdateDTO.java
│   │       ├── entity/
│   │       │   └── Book.java
│   │       ├── exception/
│   │       │   ├── DuplicateResourceException.java
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   └── ResourceNotFoundException.java
│   │       ├── repository/
│   │       │   └── BookRepository.java
│   │       └── service/
│   │           ├── BookService.java
│   │           └── BookServiceImpl.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/example/bookmanagement/
```

## API Endpoints

### Base URL: `http://localhost:8080/api/books`

### 1. CRUD Operations

#### Create a Book
- **POST** `/api/books`
- **Body**: BookRequestDTO
```json
{
  "title": "Sample Book",
  "author": "Sample Author",
  "isbn": "1234567890",
  "price": 29.99,
  "publishedYear": 2023,
  "description": "A sample book description",
  "genre": "Fiction",
  "stockQuantity": 100
}
```

#### Get All Books
- **GET** `/api/books`

#### Get Book by ID
- **GET** `/api/books/{id}`

#### Get Book by ISBN
- **GET** `/api/books/isbn/{isbn}`

#### Update a Book
- **PUT** `/api/books/{id}`
- **Body**: BookRequestDTO

#### Delete a Book
- **DELETE** `/api/books/{id}`

### 2. Search and Filter

#### Search by Title
- **GET** `/api/books/search/title?title={title}`

#### Search by Author
- **GET** `/api/books/search/author?author={author}`

#### Filter by Genre
- **GET** `/api/books/genre/{genre}`

#### Filter by Published Year
- **GET** `/api/books/year/{year}`

#### Filter by Price Range
- **GET** `/api/books/price-range?minPrice={min}&maxPrice={max}`

#### Advanced Search
- **POST** `/api/books/search/advanced`
- **Body**: BookSearchDTO
```json
{
  "title": "Sample",
  "author": "Author",
  "genre": "Fiction",
  "minPrice": 10.00,
  "maxPrice": 50.00,
  "minYear": 2020,
  "maxYear": 2024
}
```

### 3. Inventory Management

#### Update Stock Quantity
- **PUT** `/api/books/{id}/stock`
- **Body**: StockUpdateDTO
```json
{
  "stockQuantity": 50
}
```

#### Increase Stock
- **PUT** `/api/books/{id}/stock/increase?quantity={quantity}`

#### Decrease Stock
- **PUT** `/api/books/{id}/stock/decrease?quantity={quantity}`

#### Get Low Stock Books
- **GET** `/api/books/inventory/low-stock?threshold={threshold}`

#### Get Out of Stock Books
- **GET** `/api/books/inventory/out-of-stock`

### 4. Statistics and Information

#### Get Total Book Count
- **GET** `/api/books/stats/count`

#### Get All Genres
- **GET** `/api/books/genres`

#### Get Books Count by Genre
- **GET** `/api/books/stats/genre/{genre}/count`

### 5. Pagination

#### Get All Books with Pagination
- **GET** `/api/books/paginated?page={page}&size={size}&sortBy={field}&sortDir={asc|desc}`

#### Search with Pagination
- **GET** `/api/books/search/title/paginated?title={title}&page={page}&size={size}`

## Data Models

### Book Entity
- `id`: Long (Auto-generated)
- `title`: String (Required, 1-255 chars)
- `author`: String (Required, 1-255 chars)
- `isbn`: String (Required, 10-13 chars, Unique)
- `price`: BigDecimal (Required, > 0)
- `publishedYear`: Integer (Required, 1000-2100)
- `description`: String (Optional, max 1000 chars)
- `genre`: String (Required, 1-100 chars)
- `stockQuantity`: Integer (Default: 0)
- `createdAt`: LocalDateTime
- `updatedAt`: LocalDateTime

### DTOs

#### BookRequestDTO
Used for creating and updating books (without ID and timestamps).

#### BookResponseDTO
Complete book information including ID and timestamps.

#### BookSearchDTO
For advanced search with multiple criteria.

#### StockUpdateDTO
For stock quantity updates.

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Steps to Run

1. **Clone or navigate to the project directory**
   ```bash
   cd D:\FALL SEM 25-26\ADDA\LAB\BookMgmt
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - API Base URL: `http://localhost:8080/api/books`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:bookdb`
     - Username: `sa`
     - Password: (leave empty)

### Testing the API

You can use tools like:
- **Postman**
- **curl**
- **Insomnia**
- **Swagger UI** (if configured)

#### Example curl commands:

**Create a book:**
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Great Gatsby",
    "author": "F. Scott Fitzgerald",
    "isbn": "9780743273565",
    "price": 15.99,
    "publishedYear": 1925,
    "genre": "Classic Fiction",
    "stockQuantity": 50
  }'
```

**Get all books:**
```bash
curl -X GET http://localhost:8080/api/books
```

**Search by title:**
```bash
curl -X GET "http://localhost:8080/api/books/search/title?title=gatsby"
```

## Error Handling

The API provides comprehensive error handling with meaningful error messages:

- **400 Bad Request**: Validation errors or invalid input
- **404 Not Found**: Resource not found
- **409 Conflict**: Duplicate resource (e.g., ISBN already exists)
- **500 Internal Server Error**: Unexpected server errors

### Error Response Format
```json
{
  "status": 404,
  "error": "Resource Not Found",
  "message": "Book not found with id: 123",
  "timestamp": "2024-01-15T10:30:00"
}
```

## Database Schema

The application uses H2 in-memory database with the following table:

```sql
CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(13) NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL,
    published_year INTEGER NOT NULL,
    description VARCHAR(1000),
    genre VARCHAR(100) NOT NULL,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## Future Enhancements

- Add authentication and authorization
- Implement file upload for book covers
- Add book reviews and ratings
- Implement caching for better performance
- Add email notifications for low stock
- Create a frontend application
- Add logging and monitoring
- Implement API documentation with Swagger

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License.
