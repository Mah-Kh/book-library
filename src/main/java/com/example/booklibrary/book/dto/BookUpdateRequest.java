package com.example.booklibrary.book.dto;

import com.example.booklibrary.common.validation.ValidPublishYear;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookUpdateRequest(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Author is required")
        String author,
        @NotBlank(message = "ISBN is required")
        String isbn,
        @NotNull(message = "Publish year is required")
        @ValidPublishYear
        Integer publishYear
) {
}

