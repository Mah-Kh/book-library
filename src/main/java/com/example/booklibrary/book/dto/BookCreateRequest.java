package com.example.booklibrary.book.dto;

import com.example.booklibrary.common.validation.ValidPublishYear;
import jakarta.validation.constraints.*;

public record BookCreateRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Author is required")
        String author,

        @NotBlank(message = "ISBN is required")
        String isbn,

        @NotNull(message = "Publish year is required")
        @ValidPublishYear
        Integer publishYear,

        @NotNull(message = "Total copies is required")
        @PositiveOrZero(message = "Total copies cannot be negative")
        @Max(value = 500, message = "Total copies cannot exceed 500")
        Integer totalCopies
) {
}

