
package com.example.booklibrary.borrowing;

public class DuplicateActiveBorrowingException
        extends RuntimeException {

    public DuplicateActiveBorrowingException() {
        super("User has already borrowed this book.");
    }
}
