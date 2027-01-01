package com.example.booklibrary.book;

import com.example.booklibrary.book.dto.BookUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void registerBook_shouldSaveBookInDatabase() {

        // Arrange
        Book book = new Book(
                "The Psychology of Money",
                "Morgan Housel",
                "9780857197689",
                2020,
                4
        );

        // Act
        bookService.registerBook(book);

        // Assert
        Book savedBook = bookService.getBookByIsbn("9780857197689");

        assertNotNull(savedBook);
        assertEquals("The Psychology of Money", savedBook.getTitle());
        assertEquals("Morgan Housel", savedBook.getAuthor());
        assertEquals(4, savedBook.getTotalCopies());
        assertTrue(bookRepository.existsByIsbn("9780857197689"));
    }

    @Test
    void registerBook_shouldThrowException_whenIsbnAlreadyExists() {

        // Arrange
        Book firstBook = new Book(
                "The Psychology of Money",
                "Morgan Housel",
                "9780857197689",
                2020,
                4
        );

        Book secondBook = new Book(
                "Atomic Habits",
                "James Clear",
                "9780857197689", // همان ISBN کتاب اول
                2018,
                3
        );

        bookService.registerBook(firstBook);

        // Act & Assert
        assertThrows(
                DuplicateIsbnException.class,
                () -> bookService.registerBook(secondBook)
        );
    }

    @Test
    void getBookById_shouldReturnBook_whenBookExists() {

        // Arrange
        Book book = new Book(
                "The Psychology of Money",
                "Morgan Housel",
                "9780857197689",
                2020,
                4
        );

        Book savedBook = bookService.registerBook(book);

        // Act
        Book foundBook = bookService.getBookById(savedBook.getId());

        // Assert
        assertNotNull(foundBook);
        assertEquals(savedBook.getId(), foundBook.getId());
        assertEquals("The Psychology of Money", foundBook.getTitle());
        assertEquals("Morgan Housel", foundBook.getAuthor());
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() {

        // Arrange
        Book firstBook = new Book(
                "The Psychology of Money",
                "Morgan Housel",
                "9780857197689",
                2020,
                4
        );

        Book secondBook = new Book(
                "Atomic Habits",
                "James Clear",
                "9780735211292",
                2018,
                3
        );

        bookService.registerBook(firstBook);
        bookService.registerBook(secondBook);

        // Act
        var books = bookService.getAllBooks();

        // Assert
        assertEquals(2, books.size());
    }

    @Test
    void updateBook_shouldUpdateBookInDatabase() {

        // Arrange
        Book book = new Book(
                "The Psychology of Money",
                "Morgan Housel",
                "9780857197689",
                2020,
                4
        );

        Book savedBook = bookService.registerBook(book);

        BookUpdateRequest request = new BookUpdateRequest(
                "The Psychology of Money - Updated",
                "Morgan Housel",
                "9780857197689",
                2021
        );

        // Act
        bookService.updateBook(savedBook.getId(), request);

        // Assert
        Book updatedBook = bookService.getBookById(savedBook.getId());

        assertEquals("The Psychology of Money - Updated", updatedBook.getTitle());
        assertEquals(2021, updatedBook.getPublishYear());
        assertEquals("9780857197689", updatedBook.getIsbn());
    }
}
