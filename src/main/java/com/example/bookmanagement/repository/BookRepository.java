package com.example.bookmanagement.repository;

import com.example.bookmanagement.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Find books by title (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Find books by author (case-insensitive)
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Find books by genre
    List<Book> findByGenre(String genre);

    // Find books by published year
    List<Book> findByPublishedYear(Integer publishedYear);

    // Find books by ISBN
    Optional<Book> findByIsbn(String isbn);

    // Find books by price range
    List<Book> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // Find books with stock quantity greater than specified amount
    List<Book> findByStockQuantityGreaterThan(Integer stockQuantity);

    // Find books with stock quantity less than or equal to specified amount
    List<Book> findByStockQuantityLessThanEqual(Integer stockQuantity);

    // Check if ISBN already exists
    boolean existsByIsbn(String isbn);

    // Custom query to find books by multiple criteria
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:genre IS NULL OR b.genre = :genre) AND " +
           "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
           "(:minYear IS NULL OR b.publishedYear >= :minYear) AND " +
           "(:maxYear IS NULL OR b.publishedYear <= :maxYear)")
    List<Book> findBooksByCriteria(@Param("title") String title,
                                   @Param("author") String author,
                                   @Param("genre") String genre,
                                   @Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   @Param("minYear") Integer minYear,
                                   @Param("maxYear") Integer maxYear);

    // Find top selling books (assuming we might add sales tracking later)
    // For now, this could be based on stock quantity or other criteria
    @Query("SELECT b FROM Book b ORDER BY b.stockQuantity DESC")
    List<Book> findTopBooksByStockQuantity();

    // Count books by genre
    Long countByGenre(String genre);

    // Find distinct genres
    @Query("SELECT DISTINCT b.genre FROM Book b ORDER BY b.genre")
    List<String> findDistinctGenres();

    // Find books published in a specific decade
    @Query("SELECT b FROM Book b WHERE b.publishedYear >= :startYear AND b.publishedYear <= :endYear")
    List<Book> findBooksByDecade(@Param("startYear") Integer startYear,
                                 @Param("endYear") Integer endYear);
}
