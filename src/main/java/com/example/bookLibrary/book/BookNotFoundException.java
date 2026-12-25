package com.example.bookLibrary.book;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String message) {
        super(message);
    }

    public static BookNotFoundException byId(Long id) {
        return new BookNotFoundException("Book not found with id: " + id);
    }

    public static BookNotFoundException byIsbn(String isbn) {
        return new BookNotFoundException("Book not found with isbn: " + isbn);
    }
}