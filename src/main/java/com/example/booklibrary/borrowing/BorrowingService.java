
package com.example.booklibrary.borrowing;

import com.example.booklibrary.book.Book;
import com.example.booklibrary.book.BookRepository;
import com.example.booklibrary.book.BookNotFoundException;
import com.example.booklibrary.user.User;
import com.example.booklibrary.user.UserRepository;
import com.example.booklibrary.user.UserNotFoundException;
import com.example.booklibrary.borrowing.dto.BorrowingResponse;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BorrowingService(
            BorrowingRepository borrowingRepository,
            BookRepository bookRepository,
            UserRepository userRepository
    ) {
        this.borrowingRepository = borrowingRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    // Borrow a book
    public BorrowingResponse borrowBook(
            Long bookId,
            String email,
            int loanDays
    ) {

        if (loanDays <= 0) {
            throw new IllegalArgumentException(
                    "Loan days must be greater than zero."
            );
        }

        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() ->
                        BookNotFoundException.byId(bookId)
                );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        UserNotFoundException.byEmail(email)
                );

        boolean alreadyBorrowed =
                borrowingRepository.existsByBookIdAndUserIdAndStatus(
                        bookId,
                        user.getId(),
                        BorrowingStatus.BORROWED
                );

        if (alreadyBorrowed) {
            throw new DuplicateActiveBorrowingException();
        }

        book.borrowCopy();

        LocalDateTime dueDate =
                LocalDateTime.now().plusDays(loanDays);

        Borrowing borrowing =
                new Borrowing(book, user, dueDate);

        Borrowing savedBorrowing =
                borrowingRepository.save(borrowing);

        return BorrowingResponse.from(savedBorrowing);
    }

    // Return a book
    public BorrowingResponse returnBook(
            Long borrowingId,
            String email
    ) {

        Borrowing borrowing =
                borrowingRepository.findByIdForUpdate(borrowingId)
                        .orElseThrow(() ->
                                new BorrowingNotFoundException(borrowingId)
                        );

        if (!borrowing.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException(
                    "You cannot return another user's borrowing."
            );
        }

        if (!borrowing.isActive()) {
            throw new IllegalStateException(
                    "This borrowing has already been returned."
            );
        }

        Long bookId = borrowing.getBook().getId();

        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() ->
                        BookNotFoundException.byId(bookId)
                );

        book.returnCopy();

        borrowing.markAsReturned();

        return BorrowingResponse.from(borrowing);
    }

    // Get borrowing details
    @Transactional(readOnly = true)
    public BorrowingResponse getBorrowing(
            Long borrowingId,
            String email
    ) {

        Borrowing borrowing =
                borrowingRepository.findById(borrowingId)
                        .orElseThrow(() ->
                                new BorrowingNotFoundException(borrowingId)
                        );

        if (!borrowing.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException(
                    "You cannot access another user's borrowing."
            );
        }

        return BorrowingResponse.from(borrowing);
    }
}
