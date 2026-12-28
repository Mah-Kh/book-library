package com.example.booklibrary.borrowing;

public class BorrowingNotFoundException extends RuntimeException {

    public BorrowingNotFoundException(Long id) {
        super("Borrowing not found with id: " + id);
    }
}