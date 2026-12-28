
package com.example.booklibrary.borrowing;

import com.example.booklibrary.borrowing.dto.BorrowRequest;
import com.example.booklibrary.borrowing.dto.BorrowingResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {

    private final BorrowingService borrowingService;

    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    // Borrow a book
    @PostMapping
    public ResponseEntity<BorrowingResponse> borrowBook(
            @Valid @RequestBody BorrowRequest request,
            Authentication authentication
    ) {

        BorrowingResponse response =
                borrowingService.borrowBook(
                        request.bookId(),
                        authentication.getName(),
                        request.loanDays()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Return a borrowed book
    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowingResponse> returnBook(
            @PathVariable Long id,
            Authentication authentication
    ) {

        BorrowingResponse response =
                borrowingService.returnBook(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // Get borrowing details
    @GetMapping("/{id}")
    public ResponseEntity<BorrowingResponse> getBorrowing(
            @PathVariable Long id,
            Authentication authentication
    ) {

        BorrowingResponse response =
                borrowingService.getBorrowing(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
