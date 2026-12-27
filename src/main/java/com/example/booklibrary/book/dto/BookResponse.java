package com.example.booklibrary.book.dto;

import com.example.booklibrary.book.Book;
import com.example.booklibrary.book.BookStatus;


public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer publishYear,
        Integer totalCopies,
        Integer availableCopies,
        Integer borrowedCopies,
        BookStatus bookStatus
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishYear(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getBorrowedCopies(),
                book.getBookStatus()
        );
    }
}


