package com.example.booklibrary.auth.dto;

public record LoginResponse(
        String token,
        String tokenType
) {
}

