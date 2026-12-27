package com.example.booklibrary.borrowing;

import com.example.booklibrary.book.Book;
import com.example.booklibrary.book.BookRepository;
import com.example.booklibrary.book.BookNotFoundException;
import com.example.booklibrary.user.User;
import com.example.booklibrary.user.UserRepository;
import com.example.booklibrary.user.UserNotFoundException;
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

    public Borrowing borrowBook(Long bookId, Long userId, int loanDays) {

        if (loanDays <= 0) {
            throw new IllegalArgumentException(
                    "Loan days must be greater than zero."
            );
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> BookNotFoundException.byId(bookId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));

        boolean alreadyBorrowed =
                borrowingRepository.existsByBookIdAndUserIdAndStatus(
                        bookId,
                        userId,
                        BorrowingStatus.BORROWED
                );

        if (alreadyBorrowed) {
            throw new IllegalStateException(
                    "User has already borrowed this book."
            );
        }

        book.borrowCopy();

        LocalDateTime dueDate = LocalDateTime.now().plusDays(loanDays);

        Borrowing borrowing = new Borrowing(book, user, dueDate);

        return borrowingRepository.save(borrowing);
    }

    public Borrowing returnBook(Long borrowingId) {

        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Borrowing record not found."
                ));

        if (borrowing.getStatus() != BorrowingStatus.BORROWED) {
            throw new IllegalStateException(
                    "This borrowing has already been returned."
            );
        }

        borrowing.getBook().returnCopy();

        borrowing.setReturnDate(LocalDateTime.now());
        borrowing.setStatus(BorrowingStatus.RETURNED);

        return borrowing;
    }
}