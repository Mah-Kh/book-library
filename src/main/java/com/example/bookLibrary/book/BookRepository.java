package com.example.bookLibrary.book;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);

    Boolean existsByIsbn(String isbn);

    List<Book> findByBookStatus(BookStatus bookStatus);
}
