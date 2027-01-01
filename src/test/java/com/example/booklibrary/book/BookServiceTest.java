
package com.example.booklibrary.book;

import com.example.booklibrary.book.dto.BookUpdateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.util.List;
import com.example.booklibrary.book.dto.BookResponse;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void registerBook_shouldSaveBook_whenIsbnDoesNotExist() {

        // Arrange
        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        when(bookRepository.existsByIsbn(book.getIsbn()))
                .thenReturn(false);

        when(bookRepository.save(book))
                .thenReturn(book);

        // Act
        Book savedBook = bookService.registerBook(book);

        // Assert
        assertNotNull(savedBook);
        assertSame(book, savedBook);

        assertEquals("Test Driven Development", savedBook.getTitle());
        assertEquals("TEST-ISBN-001", savedBook.getIsbn());

        verify(bookRepository).existsByIsbn(book.getIsbn());
        verify(bookRepository).save(book);
    }

    @Test
    void registerBook_shouldThrowException_whenIsbnAlreadyExists() {

        // Arrange
        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        when(bookRepository.existsByIsbn(book.getIsbn()))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                DuplicateIsbnException.class,
                () -> bookService.registerBook(book)
        );

        verify(bookRepository).existsByIsbn(book.getIsbn());

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getBookById_shouldReturnBook_whenBookExists() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        // Act
        Book result = bookService.getBookById(bookId);

        // Assert
        assertNotNull(result);
        assertSame(book, result);

        verify(bookRepository).findById(bookId);
    }

    @Test
    void getBookById_shouldThrowException_whenBookDoesNotExist() {

        // Arrange
        Long bookId = 999L;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BookNotFoundException.class,
                () -> bookService.getBookById(bookId)
        );

        verify(bookRepository).findById(bookId);
    }

    @Test
    void getBookByIsbn_shouldReturnBook_whenBookExists() {

        // Arrange
        String isbn = "TEST-ISBN-001";

        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                isbn,
                2024,
                5
        );

        when(bookRepository.findByIsbn(isbn))
                .thenReturn(Optional.of(book));

        // Act
        Book result = bookService.getBookByIsbn(isbn);

        // Assert
        assertNotNull(result);
        assertSame(book, result);
        assertEquals(isbn, result.getIsbn());

        verify(bookRepository).findByIsbn(isbn);
    }

    @Test
    void getBookByIsbn_shouldThrowException_whenBookDoesNotExist() {

        // Arrange
        String isbn = "UNKNOWN-ISBN";

        when(bookRepository.findByIsbn(isbn))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BookNotFoundException.class,
                () -> bookService.getBookByIsbn(isbn)
        );

        verify(bookRepository).findByIsbn(isbn);
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() {

        // Arrange
        Book book1 = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        Book book2 = new Book(
                "Clean Architecture",
                "Another Author",
                "TEST-ISBN-002",
                2017,
                3
        );

        when(bookRepository.findAll())
                .thenReturn(List.of(book1, book2));

        // Act
        List<BookResponse> result = bookService.getAllBooks();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Test Driven Development", result.get(0).title());
        assertEquals("Clean Architecture", result.get(1).title());

        verify(bookRepository).findAll();
    }

    @Test
    void updateBook_shouldUpdateBook_whenBookExists() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Old Title",
                "Old Author",
                "OLD-ISBN",
                2020,
                5
        );

        BookUpdateRequest request = new BookUpdateRequest(
                "New Title",
                "New Author",
                "NEW-ISBN",
                2024
        );

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(bookRepository.existsByIsbn("NEW-ISBN"))
                .thenReturn(false);

        when(bookRepository.save(book))
                .thenReturn(book);

        // Act
        Book result = bookService.updateBook(bookId, request);

        // Assert
        assertEquals("New Title", result.getTitle());
        assertEquals("New Author", result.getAuthor());
        assertEquals("NEW-ISBN", result.getIsbn());
        assertEquals(2024, result.getPublishYear());

        verify(bookRepository).findById(bookId);
        verify(bookRepository).save(book);
    }

    @Test
    void updateBook_shouldThrowException_whenNewIsbnAlreadyExists() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Old Title",
                "Old Author",
                "OLD-ISBN",
                2020,
                5
        );

        BookUpdateRequest request = new BookUpdateRequest(
                "New Title",
                "New Author",
                "EXISTING-ISBN",
                2024
        );

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(bookRepository.existsByIsbn("EXISTING-ISBN"))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                DuplicateIsbnException.class,
                () -> bookService.updateBook(bookId, request)
        );

        verify(bookRepository).findById(bookId);
        verify(bookRepository).existsByIsbn("EXISTING-ISBN");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void borrowBook_shouldDecreaseAvailableCopiesAndIncreaseBorrowedCopies() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        // Act
        bookService.borrowBook(bookId);

        // Assert
        assertEquals(4, book.getAvailableCopies());
        assertEquals(1, book.getBorrowedCopies());

        verify(bookRepository).findById(bookId);
    }

    @Test
    void returnBook_shouldIncreaseAvailableCopiesAndDecreaseBorrowedCopies() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        book.borrowCopy();

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        // Act
        bookService.returnBook(bookId);

        // Assert
        assertEquals(5, book.getAvailableCopies());
        assertEquals(0, book.getBorrowedCopies());

        verify(bookRepository).findById(bookId);
    }

    @Test
    void deleteBook_shouldArchiveBook_whenBookExists() {

        // Arrange
        Long bookId = 1L;

        Book book = new Book(
                "Test Driven Development",
                "Test Author",
                "TEST-ISBN-001",
                2024,
                5
        );

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        // Act
        Book result = bookService.deleteBook(bookId);

        // Assert
        assertEquals(BookStatus.ARCHIVED, result.getBookStatus());

        assertSame(book, result);

        verify(bookRepository).findById(bookId);
    }
}
