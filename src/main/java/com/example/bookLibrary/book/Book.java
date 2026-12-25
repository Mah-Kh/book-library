package com.example.bookLibrary.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(unique = true, nullable = false)
    private String isbn;

    private Integer publishYear;

    @Column(nullable = false)
    private Integer availableCopies;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookStatus bookStatus;

    // سازنده موردنیاز JPA/Hibernate (داخل همین فایل Book.java)
    protected Book() {
    }

    public Book(String title, String author, String isbn, Integer publishYear, Integer availableCopies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishYear = publishYear;
        this.availableCopies = availableCopies != null ? availableCopies : 0;
        this.bookStatus = this.availableCopies > 0 ? BookStatus.AVAILABLE : BookStatus.OUT_OF_STOCK;
    }

    // --- متدهای دامنه‌ای ---
    public void borrowCopy() {
        if (this.bookStatus == BookStatus.ARCHIVED) {
            throw new IllegalStateException("Archived books cannot be borrowed.");
        }
        if (this.availableCopies == null || this.availableCopies <= 0) {
            throw new IllegalStateException("No available copies left.");
        }
        this.availableCopies -= 1;
        if (this.availableCopies == 0) {
            this.bookStatus = BookStatus.OUT_OF_STOCK;
        }
    }

    public void returnCopy() {
        int current = this.availableCopies != null ? this.availableCopies : 0;
        this.availableCopies = current + 1;
        if (this.bookStatus != BookStatus.ARCHIVED) {
            this.bookStatus = BookStatus.AVAILABLE;
        }
    }

    public void archive() {
        this.bookStatus = BookStatus.ARCHIVED;
    }

    // --- Getterها (و setterهای کنترل‌شده در صورت نیاز) ---
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublishYear() {
        return publishYear;
    }

    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }

    public BookStatus getBookStatus() {
        return bookStatus;
    }
}