
package com.example.booklibrary.borrowing;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BorrowingRepository
        extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findByUserId(Long userId);

    List<Borrowing> findByBookId(Long bookId);

    boolean existsByBookIdAndUserIdAndStatus(
            Long bookId,
            Long userId,
            BorrowingStatus status
    );

    Optional<Borrowing> findByIdAndUserId(
            Long borrowingId,
            Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b
            FROM Borrowing b
            WHERE b.id = :id
            """)
    Optional<Borrowing> findByIdForUpdate(
            @Param("id") Long id
    );
}
