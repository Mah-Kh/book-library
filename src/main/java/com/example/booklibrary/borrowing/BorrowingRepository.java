package com.example.booklibrary.borrowing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findByUserId(Long userId);

    List<Borrowing> findByBookId(Long bookId);

    boolean existsByBookIdAndUserIdAndStatus(
            Long bookId,
            Long userId,
            BorrowingStatus status
    );
}
