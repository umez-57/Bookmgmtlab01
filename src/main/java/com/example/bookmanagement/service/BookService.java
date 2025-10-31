package com.example.bookmanagement.service;

import com.example.bookmanagement.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookService {

    // Basic CRUD operations
    Book createBook(Book book);
    Optional<Book> getBookById(Long id);
    Book updateBook(Long id, Book book);
    void deleteBook(Long id);
    List<Book> getAllBooks();

    // Advanced search operations
    List<Book> searchBooksByTitle(String title);
    List<Book> searchBooksByAuthor(String author);
    List<Book> getBooksByGenre(String genre);
    List<Book> getBooksByPublishedYear(Integer year);
    Optional<Book> getBookByIsbn(String isbn);
    List<Book> getBooksByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    List<Book> getBooksWithLowStock(Integer threshold);

    // Advanced filtering
    List<Book> searchBooksByCriteria(String title, String author, String genre,
                                   BigDecimal minPrice, BigDecimal maxPrice,
                                   Integer minYear, Integer maxYear);

    // Inventory management
    Book updateStock(Long id, Integer newStockQuantity);
    Book increaseStock(Long id, Integer quantity);
    Book decreaseStock(Long id, Integer quantity);
    Integer getTotalStockQuantity();
    List<Book> getOutOfStockBooks();

    // Statistics and analytics
    Long getTotalBookCount();
    List<String> getAllGenres();
    Long getBooksCountByGenre(String genre);
    List<Book> getBooksByDecade(Integer startYear, Integer endYear);

    // Pagination support
    Page<Book> getAllBooks(Pageable pageable);
    Page<Book> searchBooksByTitle(String title, Pageable pageable);
    Page<Book> getBooksByGenre(String genre, Pageable pageable);

    // Validation methods
    boolean isIsbnUnique(String isbn);
    boolean isIsbnUniqueForUpdate(String isbn, Long excludeId);
    boolean isBookExists(Long id);
}
