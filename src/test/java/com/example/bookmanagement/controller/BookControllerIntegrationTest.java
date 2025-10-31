package com.example.bookmanagement.controller;

import com.example.bookmanagement.dto.BookRequestDTO;
import com.example.bookmanagement.entity.Book;
import com.example.bookmanagement.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    @Test
    void shouldCreateAndRetrieveBook() throws Exception {
        BookRequestDTO request = new BookRequestDTO(
                "Integration Testing",
                "Test Author",
                "1111111111",
                new BigDecimal("25.50"),
                2022,
                "Testing"
        );
        request.setStockQuantity(7);
        request.setDescription("A book used for integration testing.");

        // Create book
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Integration Testing"));

        // Verify repository state
        assertThat(bookRepository.findAll()).hasSize(1);

        Book savedBook = bookRepository.findAll().get(0);

        // Retrieve by ID
        mockMvc.perform(get("/api/books/" + savedBook.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Integration Testing"))
                .andExpect(jsonPath("$.isbn").value("1111111111"));
    }

    @Test
    void shouldUpdateBook() throws Exception {
        Book existing = new Book(
                "Original Title",
                "Original Author",
                "2222222222",
                new BigDecimal("30.00"),
                2021,
                "Technology"
        );
        existing.setStockQuantity(12);
        existing.setDescription("Original description");
        Book saved = bookRepository.save(existing);

        BookRequestDTO updates = new BookRequestDTO(
                "Updated Title",
                "Updated Author",
                "2222222222",
                new BigDecimal("35.00"),
                2023,
                "Updated Genre"
        );
        updates.setStockQuantity(15);
        updates.setDescription("Updated description");

        mockMvc.perform(put("/api/books/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.genre").value("Updated Genre"))
                .andExpect(jsonPath("$.stockQuantity").value(15));
    }

    @Test
    void shouldDeleteBook() throws Exception {
        Book existing = new Book(
                "Delete Me",
                "Delete Author",
                "3333333333",
                new BigDecimal("15.00"),
                2020,
                "Drama"
        );
        existing.setStockQuantity(5);
        Book saved = bookRepository.save(existing);

        mockMvc.perform(delete("/api/books/" + saved.getId()))
                .andExpect(status().isNoContent());

        assertThat(bookRepository.existsById(saved.getId())).isFalse();
    }
}


