package com.example.bookmanagement.config;

import com.example.bookmanagement.entity.Book;
import com.example.bookmanagement.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private BookRepository bookRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only load data if the database is empty
        if (bookRepository.count() == 0) {
            loadSampleBooks();
        }
    }

    private void loadSampleBooks() {
        // Sample book data
        Book[] books = {
            new Book("Clean Code", "Robert C. Martin", "9780132350884", new BigDecimal("45.99"), 2008, "Technology"),
            new Book("The Pragmatic Programmer", "Andrew Hunt", "9780201616224", new BigDecimal("39.99"), 1999, "Technology"),
            new Book("Design Patterns", "Gang of Four", "9780201633612", new BigDecimal("54.99"), 1994, "Technology"),
            new Book("Effective Java", "Joshua Bloch", "9780134685991", new BigDecimal("49.99"), 2017, "Technology"),
            new Book("Spring in Action", "Craig Walls", "9781617294945", new BigDecimal("44.99"), 2018, "Technology"),
            new Book("To Kill a Mockingbird", "Harper Lee", "9780061120084", new BigDecimal("14.99"), 1960, "Classic Fiction"),
            new Book("1984", "George Orwell", "9780451524935", new BigDecimal("13.99"), 1949, "Classic Fiction"),
            new Book("Pride and Prejudice", "Jane Austen", "9780141439518", new BigDecimal("12.99"), 1813, "Romance"),
            new Book("The Catcher in the Rye", "J.D. Salinger", "9780316769174", new BigDecimal("15.99"), 1951, "Classic Fiction"),
            new Book("Harry Potter and the Philosopher's Stone", "J.K. Rowling", "9780747532699", new BigDecimal("19.99"), 1997, "Fantasy")
        };

        // Set additional properties and save books
        for (int i = 0; i < books.length; i++) {
            Book book = books[i];
            
            // Set descriptions
            switch (i) {
                case 0:
                    book.setDescription("A handbook of agile software craftsmanship");
                    book.setStockQuantity(25);
                    break;
                case 1:
                    book.setDescription("From journeyman to master");
                    book.setStockQuantity(18);
                    break;
                case 2:
                    book.setDescription("Elements of reusable object-oriented software");
                    book.setStockQuantity(12);
                    break;
                case 3:
                    book.setDescription("Best practices for the Java platform");
                    book.setStockQuantity(20);
                    break;
                case 4:
                    book.setDescription("Covers Spring 5 and Spring Boot 2");
                    book.setStockQuantity(15);
                    break;
                case 5:
                    book.setDescription("A gripping tale of racial injustice and childhood innocence");
                    book.setStockQuantity(30);
                    break;
                case 6:
                    book.setDescription("A dystopian social science fiction novel");
                    book.setStockQuantity(22);
                    break;
                case 7:
                    book.setDescription("A romantic novel of manners");
                    book.setStockQuantity(28);
                    break;
                case 8:
                    book.setDescription("The adventures of Holden Caulfield");
                    book.setStockQuantity(16);
                    break;
                case 9:
                    book.setDescription("The boy who lived - first adventure");
                    book.setStockQuantity(35);
                    break;
            }

            bookRepository.save(book);
        }

        System.out.println("✅ Sample data loaded successfully! Added " + books.length + " books to the database.");
    }
}
