
package com.example.booklibrary.borrowing.dto;

import com.example.booklibrary.borrowing.Borrowing;
import com.example.booklibrary.borrowing.BorrowingStatus;

import java.time.LocalDateTime;

public record BorrowingResponse(

        Long id,
        Long bookId,
        String bookTitle,
        Long userId,
        String userEmail,
        LocalDateTime borrowDate,
        LocalDateTime dueDate,
        LocalDateTime returnDate,
        BorrowingStatus status

) {

    public static BorrowingResponse from(Borrowing borrowing) {

        return new BorrowingResponse(
                borrowing.getId(),
                borrowing.getBook().getId(),
                borrowing.getBook().getTitle(),
                borrowing.getUser().getId(),
                borrowing.getUser().getEmail(),
                borrowing.getBorrowDate(),
                borrowing.getDueDate(),
                borrowing.getReturnDate(),
                borrowing.getStatus()
        );
    }
}
