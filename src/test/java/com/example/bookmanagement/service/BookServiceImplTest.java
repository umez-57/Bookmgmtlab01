package com.example.bookmanagement.service;

import com.example.bookmanagement.entity.Book;
import com.example.bookmanagement.exception.DuplicateResourceException;
import com.example.bookmanagement.exception.ResourceNotFoundException;
import com.example.bookmanagement.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book();
        sampleBook.setId(1L);
        sampleBook.setTitle("Sample Book");
        sampleBook.setAuthor("Test Author");
        sampleBook.setIsbn("1234567890");
        sampleBook.setPrice(new BigDecimal("19.99"));
        sampleBook.setPublishedYear(2024);
        sampleBook.setGenre("Testing");
        sampleBook.setStockQuantity(10);
    }

    @Test
    void createBook_shouldSave_whenIsbnUnique() {
        // given
        given(bookRepository.existsByIsbn(sampleBook.getIsbn())).willReturn(false);
        given(bookRepository.save(any(Book.class))).willReturn(sampleBook);

        // when
        Book created = bookService.createBook(sampleBook);

        // then
        assertThat(created).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Sample Book");
        verify(bookRepository).save(sampleBook);
    }

    @Test
    void createBook_shouldThrowException_whenIsbnExists() {
        // given
        given(bookRepository.existsByIsbn(sampleBook.getIsbn())).willReturn(true);

        // when/then
        assertThatThrownBy(() -> bookService.createBook(sampleBook))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining(sampleBook.getIsbn());
    }

    @Test
    void deleteBook_shouldDelete_whenExists() {
        // given
        given(bookRepository.existsById(sampleBook.getId())).willReturn(true);

        // when
        bookService.deleteBook(sampleBook.getId());

        // then
        verify(bookRepository).deleteById(eq(sampleBook.getId()));
    }

    @Test
    void deleteBook_shouldThrow_whenNotExists() {
        // given
        given(bookRepository.existsById(sampleBook.getId())).willReturn(false);

        // when/then
        assertThatThrownBy(() -> bookService.deleteBook(sampleBook.getId()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    void updateBook_shouldPersistChanges_whenValid() {
        // given
        Book updates = new Book();
        updates.setTitle("Updated Title");
        updates.setAuthor("Updated Author");
        updates.setIsbn("0987654321");
        updates.setPrice(new BigDecimal("29.99"));
        updates.setPublishedYear(2023);
        updates.setGenre("Updated Genre");
        updates.setStockQuantity(5);

        given(bookRepository.findById(sampleBook.getId())).willReturn(Optional.of(sampleBook));
        given(bookRepository.existsByIsbn(updates.getIsbn())).willReturn(false);
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));

        // when
        Book updated = bookService.updateBook(sampleBook.getId(), updates);

        // then
        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        assertThat(updated.getAuthor()).isEqualTo("Updated Author");
        assertThat(updated.getIsbn()).isEqualTo("0987654321");
        assertThat(updated.getPrice()).isEqualTo(new BigDecimal("29.99"));
        assertThat(updated.getStockQuantity()).isEqualTo(5);
    }
}


