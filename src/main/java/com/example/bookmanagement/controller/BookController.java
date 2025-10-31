package com.example.bookmanagement.controller;

import com.example.bookmanagement.dto.BookRequestDTO;
import com.example.bookmanagement.dto.BookResponseDTO;
import com.example.bookmanagement.dto.BookSearchDTO;
import com.example.bookmanagement.dto.StockUpdateDTO;
import com.example.bookmanagement.entity.Book;
import com.example.bookmanagement.service.BookService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Convert Book entity to BookResponseDTO
    private BookResponseDTO convertToDTO(Book book) {
        return new BookResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPrice(),
                book.getPublishedYear(),
                book.getDescription(),
                book.getGenre(),
                book.getStockQuantity(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }

    // Convert BookRequestDTO to Book entity
    private Book convertToEntity(BookRequestDTO bookRequestDTO) {
        Book book = new Book();
        book.setTitle(bookRequestDTO.getTitle());
        book.setAuthor(bookRequestDTO.getAuthor());
        book.setIsbn(bookRequestDTO.getIsbn());
        book.setPrice(bookRequestDTO.getPrice());
        book.setPublishedYear(bookRequestDTO.getPublishedYear());
        book.setDescription(bookRequestDTO.getDescription());
        book.setGenre(bookRequestDTO.getGenre());
        book.setStockQuantity(bookRequestDTO.getStockQuantity());
        return book;
    }

    // CREATE - Add a new book
    @PostMapping
    public ResponseEntity<BookResponseDTO> createBook(@Valid @RequestBody BookRequestDTO bookRequestDTO) {
        Book book = convertToEntity(bookRequestDTO);
        Book savedBook = bookService.createBook(book);
        BookResponseDTO responseDTO = convertToDTO(savedBook);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    // READ - Get all books
    @GetMapping
    public ResponseEntity<List<BookResponseDTO>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // READ - Get book by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable Long id) {
        Optional<Book> book = bookService.getBookById(id);
        if (book.isPresent()) {
            BookResponseDTO responseDTO = convertToDTO(book.get());
            return ResponseEntity.ok(responseDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // READ - Get book by ISBN
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookResponseDTO> getBookByIsbn(@PathVariable String isbn) {
        Optional<Book> book = bookService.getBookByIsbn(isbn);
        if (book.isPresent()) {
            BookResponseDTO responseDTO = convertToDTO(book.get());
            return ResponseEntity.ok(responseDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // UPDATE - Update a book
    @PutMapping("/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(@PathVariable Long id,
                                                     @Valid @RequestBody BookRequestDTO bookRequestDTO) {
        try {
            Book book = convertToEntity(bookRequestDTO);
            Book updatedBook = bookService.updateBook(id, book);
            BookResponseDTO responseDTO = convertToDTO(updatedBook);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE - Delete a book
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        try {
            bookService.deleteBook(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // SEARCH - Search books by title
    @GetMapping("/search/title")
    public ResponseEntity<List<BookResponseDTO>> searchBooksByTitle(@RequestParam String title) {
        List<Book> books = bookService.searchBooksByTitle(title);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // SEARCH - Search books by author
    @GetMapping("/search/author")
    public ResponseEntity<List<BookResponseDTO>> searchBooksByAuthor(@RequestParam String author) {
        List<Book> books = bookService.searchBooksByAuthor(author);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // FILTER - Get books by genre
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<BookResponseDTO>> getBooksByGenre(@PathVariable String genre) {
        List<Book> books = bookService.getBooksByGenre(genre);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // FILTER - Get books by published year
    @GetMapping("/year/{year}")
    public ResponseEntity<List<BookResponseDTO>> getBooksByPublishedYear(@PathVariable Integer year) {
        List<Book> books = bookService.getBooksByPublishedYear(year);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // FILTER - Get books by price range
    @GetMapping("/price-range")
    public ResponseEntity<List<BookResponseDTO>> getBooksByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<Book> books = bookService.getBooksByPriceRange(minPrice, maxPrice);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // ADVANCED SEARCH - Search with multiple criteria
    @PostMapping("/search/advanced")
    public ResponseEntity<List<BookResponseDTO>> searchBooksAdvanced(@RequestBody BookSearchDTO searchDTO) {
        List<Book> books = bookService.searchBooksByCriteria(
                searchDTO.getTitle(),
                searchDTO.getAuthor(),
                searchDTO.getGenre(),
                searchDTO.getMinPrice(),
                searchDTO.getMaxPrice(),
                searchDTO.getMinYear(),
                searchDTO.getMaxYear()
        );
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // INVENTORY - Update stock quantity
    @PutMapping("/{id}/stock")
    public ResponseEntity<BookResponseDTO> updateStock(@PathVariable Long id,
                                                      @Valid @RequestBody StockUpdateDTO stockUpdateDTO) {
        try {
            Book updatedBook = bookService.updateStock(id, stockUpdateDTO.getStockQuantity());
            BookResponseDTO responseDTO = convertToDTO(updatedBook);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // INVENTORY - Increase stock
    @PutMapping("/{id}/stock/increase")
    public ResponseEntity<BookResponseDTO> increaseStock(@PathVariable Long id,
                                                        @RequestParam Integer quantity) {
        try {
            Book updatedBook = bookService.increaseStock(id, quantity);
            BookResponseDTO responseDTO = convertToDTO(updatedBook);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // INVENTORY - Decrease stock
    @PutMapping("/{id}/stock/decrease")
    public ResponseEntity<BookResponseDTO> decreaseStock(@PathVariable Long id,
                                                        @RequestParam Integer quantity) {
        try {
            Book updatedBook = bookService.decreaseStock(id, quantity);
            BookResponseDTO responseDTO = convertToDTO(updatedBook);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // INVENTORY - Get books with low stock
    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<BookResponseDTO>> getBooksWithLowStock(@RequestParam(defaultValue = "5") Integer threshold) {
        List<Book> books = bookService.getBooksWithLowStock(threshold);
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // INVENTORY - Get out of stock books
    @GetMapping("/inventory/out-of-stock")
    public ResponseEntity<List<BookResponseDTO>> getOutOfStockBooks() {
        List<Book> books = bookService.getOutOfStockBooks();
        List<BookResponseDTO> bookDTOs = books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    // STATISTICS - Get total book count
    @GetMapping("/stats/count")
    public ResponseEntity<Long> getTotalBookCount() {
        Long count = bookService.getTotalBookCount();
        return ResponseEntity.ok(count);
    }

    // STATISTICS - Get all genres
    @GetMapping("/genres")
    public ResponseEntity<List<String>> getAllGenres() {
        List<String> genres = bookService.getAllGenres();
        return ResponseEntity.ok(genres);
    }

    // STATISTICS - Get books count by genre
    @GetMapping("/stats/genre/{genre}/count")
    public ResponseEntity<Long> getBooksCountByGenre(@PathVariable String genre) {
        Long count = bookService.getBooksCountByGenre(genre);
        return ResponseEntity.ok(count);
    }

    // PAGINATION - Get all books with pagination
    @GetMapping("/paginated")
    public ResponseEntity<Page<BookResponseDTO>> getAllBooksPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<Book> bookPage = bookService.getAllBooks(pageable);
        Page<BookResponseDTO> bookDTOPage = bookPage.map(this::convertToDTO);

        return ResponseEntity.ok(bookDTOPage);
    }

    // PAGINATION - Search books by title with pagination
    @GetMapping("/search/title/paginated")
    public ResponseEntity<Page<BookResponseDTO>> searchBooksByTitlePaginated(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> bookPage = bookService.searchBooksByTitle(title, pageable);
        Page<BookResponseDTO> bookDTOPage = bookPage.map(this::convertToDTO);

        return ResponseEntity.ok(bookDTOPage);
    }
}
