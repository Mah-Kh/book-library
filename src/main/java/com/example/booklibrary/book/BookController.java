package com.example.booklibrary.book;

import com.example.booklibrary.book.dto.BookCreateRequest;
import com.example.booklibrary.book.dto.BookResponse;
import com.example.booklibrary.book.dto.BookUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@RequestBody @Valid BookCreateRequest request) {
        Book book = new Book(
                request.title(),
                request.author(),
                request.isbn(),
                request.publishYear(),
                request.totalCopies()
        );
        Book savedBook = bookService.registerBook(book);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BookResponse.from(savedBook));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @RequestBody @Valid BookUpdateRequest request
    ) {
        Book updatedBook = bookService.updateBook(id, request);

        return ResponseEntity.ok(BookResponse.from(updatedBook));
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>>  getAllBooks() {
        List<BookResponse> books = bookService.getAllBooks();
        return ResponseEntity.status(HttpStatus.OK)
                .body(books);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById (@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(BookResponse.from(book));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BookResponse> deleteBookById (@PathVariable Long id) {
        Book deletedBook = bookService.deleteBook(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(BookResponse.from(deletedBook));
    }

}

