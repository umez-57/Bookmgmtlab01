package com.example.bookmanagement.service;

import com.example.bookmanagement.entity.Book;
import com.example.bookmanagement.exception.ResourceNotFoundException;
import com.example.bookmanagement.exception.DuplicateResourceException;
import com.example.bookmanagement.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book createBook(Book book) {
        // Check if ISBN already exists
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new DuplicateResourceException("Book with ISBN " + book.getIsbn() + " already exists");
        }

        // Set default stock quantity if not provided
        if (book.getStockQuantity() == null) {
            book.setStockQuantity(0);
        }

        return bookRepository.save(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public Book updateBook(Long id, Book updatedBook) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        // Check if ISBN is being changed and if it's unique
        if (!existingBook.getIsbn().equals(updatedBook.getIsbn()) &&
            bookRepository.existsByIsbn(updatedBook.getIsbn())) {
            throw new DuplicateResourceException("Book with ISBN " + updatedBook.getIsbn() + " already exists");
        }

        // Update fields
        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setIsbn(updatedBook.getIsbn());
        existingBook.setPrice(updatedBook.getPrice());
        existingBook.setPublishedYear(updatedBook.getPublishedYear());
        existingBook.setDescription(updatedBook.getDescription());
        existingBook.setGenre(updatedBook.getGenre());

        // Only update stock quantity if it's provided
        if (updatedBook.getStockQuantity() != null) {
            existingBook.setStockQuantity(updatedBook.getStockQuantity());
        }

        return bookRepository.save(existingBook);
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> searchBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByGenre(String genre) {
        return bookRepository.findByGenre(genre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByPublishedYear(Integer year) {
        return bookRepository.findByPublishedYear(year);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return bookRepository.findByPriceBetween(minPrice, maxPrice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksWithLowStock(Integer threshold) {
        return bookRepository.findByStockQuantityLessThanEqual(threshold);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> searchBooksByCriteria(String title, String author, String genre,
                                          BigDecimal minPrice, BigDecimal maxPrice,
                                          Integer minYear, Integer maxYear) {
        return bookRepository.findBooksByCriteria(title, author, genre, minPrice, maxPrice, minYear, maxYear);
    }

    @Override
    public Book updateStock(Long id, Integer newStockQuantity) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (newStockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }

        book.setStockQuantity(newStockQuantity);
        return bookRepository.save(book);
    }

    @Override
    public Book increaseStock(Long id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to increase must be positive");
        }

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        book.setStockQuantity(book.getStockQuantity() + quantity);
        return bookRepository.save(book);
    }

    @Override
    public Book decreaseStock(Long id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to decrease must be positive");
        }

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (book.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + book.getStockQuantity());
        }

        book.setStockQuantity(book.getStockQuantity() - quantity);
        return bookRepository.save(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getTotalStockQuantity() {
        return bookRepository.findAll().stream()
                .mapToInt(Book::getStockQuantity)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getOutOfStockBooks() {
        return bookRepository.findByStockQuantityLessThanEqual(0);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalBookCount() {
        return bookRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllGenres() {
        return bookRepository.findDistinctGenres();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getBooksCountByGenre(String genre) {
        return bookRepository.countByGenre(genre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByDecade(Integer startYear, Integer endYear) {
        return bookRepository.findBooksByDecade(startYear, endYear);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> searchBooksByTitle(String title, Pageable pageable) {
        // For Spring Boot 2.7, we need to create a custom method or use findAll with filtering
        // Since our repository doesn't have the paginated version, we'll implement it differently
        List<Book> allBooks = bookRepository.findByTitleContainingIgnoreCase(title);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allBooks.size());

        List<Book> pageContent = allBooks.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, allBooks.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> getBooksByGenre(String genre, Pageable pageable) {
        // For Spring Boot 2.7, we need to create a custom method or use findAll with filtering
        List<Book> allBooks = bookRepository.findByGenre(genre);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allBooks.size());

        List<Book> pageContent = allBooks.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, allBooks.size());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isIsbnUnique(String isbn) {
        return !bookRepository.existsByIsbn(isbn);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isIsbnUniqueForUpdate(String isbn, Long excludeId) {
        Optional<Book> book = bookRepository.findByIsbn(isbn);
        return !book.isPresent() || book.get().getId().equals(excludeId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBookExists(Long id) {
        return bookRepository.existsById(id);
    }
}
