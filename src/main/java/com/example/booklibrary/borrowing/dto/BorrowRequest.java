
package com.example.booklibrary.borrowing.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(

        @NotNull(message = "Book ID is required.")
        Long bookId,

        @NotNull(message = "Loan days are required.")
        @Min(value = 1, message = "Loan days must be at least 1.")
        @Max(value = 60, message = "Loan days cannot exceed 60.")
        Integer loanDays

) {
}
