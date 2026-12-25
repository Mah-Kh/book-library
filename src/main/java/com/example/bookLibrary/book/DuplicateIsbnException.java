package com.example.bookLibrary.book;

public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String message) {
        super(message);
    }

    public static DuplicateIsbnException forIsbn(String isbn) {
        return new DuplicateIsbnException("Book with isbn already exists: " + isbn);
    }
}