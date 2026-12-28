
package com.example.booklibrary.borrowing;

import com.example.booklibrary.book.Book;
import com.example.booklibrary.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrowings")
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime borrowDate;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    private LocalDateTime returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowingStatus status;

    protected Borrowing() {
    }

    public Borrowing(Book book, User user, LocalDateTime dueDate) {
        this.book = book;
        this.user = user;
        this.dueDate = dueDate;
        this.status = BorrowingStatus.BORROWED;
    }

    @PrePersist
    private void onCreate() {
        this.borrowDate = LocalDateTime.now();
    }

    public void markAsReturned() {

        if (this.status != BorrowingStatus.BORROWED) {
            throw new IllegalStateException(
                    "This borrowing has already been returned."
            );
        }

        this.returnDate = LocalDateTime.now();
        this.status = BorrowingStatus.RETURNED;
    }

    public boolean isActive() {
        return this.status == BorrowingStatus.BORROWED;
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public BorrowingStatus getStatus() {
        return status;
    }
}
